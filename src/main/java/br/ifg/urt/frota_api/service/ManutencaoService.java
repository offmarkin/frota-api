package br.ifg.urt.frota_api.service;

import br.ifg.urt.frota_api.dto.manutencao.AlertaManutencaoDTO;
import br.ifg.urt.frota_api.dto.manutencao.ManutencaoRequestDTO;
import br.ifg.urt.frota_api.dto.manutencao.ManutencaoResponseDTO;
import br.ifg.urt.frota_api.exception.RecursoNaoEncontradoException;
import br.ifg.urt.frota_api.mapper.ManutencaoMapper;
import br.ifg.urt.frota_api.model.entity.Manutencao;
import br.ifg.urt.frota_api.model.entity.Veiculo;
import br.ifg.urt.frota_api.model.enums.SituacaoVencimento;
import br.ifg.urt.frota_api.repository.ManutencaoRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class ManutencaoService {

    private final ManutencaoRepository repository;
    private final ManutencaoMapper mapper;
    private final VeiculoService veiculoService;

    public ManutencaoService(ManutencaoRepository repository, ManutencaoMapper mapper, VeiculoService veiculoService) {
        this.repository = repository;
        this.mapper = mapper;
        this.veiculoService = veiculoService;
    }

    @Transactional(readOnly = true)
    public Page<ManutencaoResponseDTO> listar(Long veiculoId, Pageable pageable) {
        Page<Manutencao> pagina = veiculoId == null
                ? repository.findAll(pageable)
                : repository.findByVeiculoId(veiculoId, pageable);
        return pagina.map(mapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public ManutencaoResponseDTO buscarPorId(Long id) {
        return mapper.toResponseDTO(buscarEntidade(id));
    }

    @Caching(evict = {
            @CacheEvict(value = "veiculos", key = "#dto.veiculoId()"),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    @Transactional
    public ManutencaoResponseDTO registrar(ManutencaoRequestDTO dto) {
        Veiculo veiculo = veiculoService.buscarEntidadeAtiva(dto.veiculoId());
        Manutencao manutencao = mapper.toEntity(dto);
        manutencao.setVeiculo(veiculo);
        manutencao.agendarProxima(dto.intervaloKm(), dto.intervaloMeses());
        veiculo.atualizarQuilometragem(dto.km());
        return mapper.toResponseDTO(repository.save(manutencao));
    }

    @Caching(evict = {
            @CacheEvict(value = "veiculos", allEntries = true),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    @Transactional
    public ManutencaoResponseDTO atualizar(Long id, ManutencaoRequestDTO dto) {
        Manutencao manutencao = buscarEntidade(id);
        Veiculo veiculo = veiculoService.buscarEntidadeAtiva(dto.veiculoId());
        mapper.updateEntity(dto, manutencao);
        manutencao.setVeiculo(veiculo);
        manutencao.agendarProxima(dto.intervaloKm(), dto.intervaloMeses());
        veiculo.atualizarQuilometragem(dto.km());
        return mapper.toResponseDTO(manutencao);
    }

    @CacheEvict(value = "dashboard", allEntries = true)
    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarEntidade(id));
    }

    /**
     * Alertas de manutenção: dispara quando falta até {@code antecedenciaKm} km
     * OU até {@code antecedenciaDias} dias para a próxima revisão (o que vier primeiro).
     */
    @Transactional(readOnly = true)
    public List<AlertaManutencaoDTO> alertas(long antecedenciaKm, int antecedenciaDias) {
        LocalDate hoje = LocalDate.now();
        List<AlertaManutencaoDTO> alertas = new ArrayList<>();

        for (Manutencao m : repository.findPlanosVigentes()) {
            Veiculo v = m.getVeiculo();
            Long kmRestantes = m.getProximaKm() != null ? m.getProximaKm() - v.getKmAtual() : null;
            Long diasRestantes = m.getProximaData() != null ? ChronoUnit.DAYS.between(hoje, m.getProximaData()) : null;

            boolean vencidaKm = kmRestantes != null && kmRestantes <= 0;
            boolean vencidaData = diasRestantes != null && diasRestantes < 0;
            boolean proximaKm = kmRestantes != null && kmRestantes <= antecedenciaKm;
            boolean proximaData = diasRestantes != null && diasRestantes <= antecedenciaDias;

            if (!(vencidaKm || vencidaData || proximaKm || proximaData)) {
                continue;
            }
            SituacaoVencimento situacao = (vencidaKm || vencidaData) ? SituacaoVencimento.VENCIDO : SituacaoVencimento.A_VENCER;
            alertas.add(new AlertaManutencaoDTO(
                    m.getId(), v.getId(), v.getPlaca().formatada(), m.getServico(),
                    v.getKmAtual(), m.getProximaKm(), kmRestantes, m.getProximaData(), diasRestantes,
                    situacao, motivo(kmRestantes, diasRestantes)));
        }

        alertas.sort(Comparator.comparing(AlertaManutencaoDTO::situacao) // VENCIDO antes de A_VENCER
                .thenComparing(a -> Objects.requireNonNullElse(a.diasRestantes(), Long.MAX_VALUE))
                .thenComparing(a -> Objects.requireNonNullElse(a.kmRestantes(), Long.MAX_VALUE)));
        return alertas;
    }

    private String motivo(Long kmRestantes, Long diasRestantes) {
        List<String> partes = new ArrayList<>();
        if (kmRestantes != null) {
            partes.add(kmRestantes <= 0 ? "passou " + (-kmRestantes) + " km do limite" : "faltam " + kmRestantes + " km");
        }
        if (diasRestantes != null) {
            partes.add(diasRestantes < 0 ? "venceu há " + (-diasRestantes) + " dias" : "faltam " + diasRestantes + " dias");
        }
        return String.join(" / ", partes);
    }

    private Manutencao buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Manutenção " + id + " não encontrada"));
    }
}
