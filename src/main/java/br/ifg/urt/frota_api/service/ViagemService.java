package br.ifg.urt.frota_api.service;

import br.ifg.urt.frota_api.dto.viagem.DevolucaoRequestDTO;
import br.ifg.urt.frota_api.dto.viagem.RetiradaRequestDTO;
import br.ifg.urt.frota_api.dto.viagem.ViagemResponseDTO;
import br.ifg.urt.frota_api.exception.ConflitoException;
import br.ifg.urt.frota_api.exception.RecursoNaoEncontradoException;
import br.ifg.urt.frota_api.exception.RegraNegocioException;
import br.ifg.urt.frota_api.mapper.ViagemMapper;
import br.ifg.urt.frota_api.model.entity.Motorista;
import br.ifg.urt.frota_api.model.entity.Veiculo;
import br.ifg.urt.frota_api.model.entity.Viagem;
import br.ifg.urt.frota_api.model.enums.StatusVeiculo;
import br.ifg.urt.frota_api.repository.VeiculoRepository;
import br.ifg.urt.frota_api.repository.ViagemRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class ViagemService {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ViagemRepository repository;
    private final ViagemMapper mapper;
    private final VeiculoRepository veiculoRepository;
    private final MotoristaService motoristaService;

    public ViagemService(ViagemRepository repository, ViagemMapper mapper,
                         VeiculoRepository veiculoRepository, MotoristaService motoristaService) {
        this.repository = repository;
        this.mapper = mapper;
        this.veiculoRepository = veiculoRepository;
        this.motoristaService = motoristaService;
    }

    @Transactional(readOnly = true)
    public Page<ViagemResponseDTO> listar(Long veiculoId, Long motoristaId, Boolean emAndamento, Pageable pageable) {
        return repository.buscar(veiculoId, motoristaId, emAndamento, pageable).map(mapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public ViagemResponseDTO buscarPorId(Long id) {
        return mapper.toResponseDTO(buscarEntidade(id));
    }

    /**
     * Retirada do veículo. Regras:
     * veículo ATIVO (não inativo nem em manutenção) e livre; motorista ativo, com CNH válida
     * e sem outra viagem aberta; km inicial não pode ser menor que o km atual do veículo.
     */
    @CacheEvict(value = "dashboard", allEntries = true)
    @Transactional
    public ViagemResponseDTO retirar(RetiradaRequestDTO dto) {
        Veiculo veiculo = veiculoRepository.findByIdParaAtualizacao(dto.veiculoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo " + dto.veiculoId() + " não encontrado"));
        if (veiculo.getStatus() != StatusVeiculo.ATIVO) {
            throw new RegraNegocioException("O veículo " + veiculo.getPlaca().formatada()
                    + " não está disponível (status " + veiculo.getStatus() + ")");
        }
        repository.findFirstByVeiculoIdAndDataHoraDevolucaoIsNull(veiculo.getId()).ifPresent(aberta -> {
            throw new ConflitoException("O veículo " + veiculo.getPlaca().formatada() + " já está em uso por "
                    + aberta.getMotorista().getNome() + " desde " + aberta.getDataHoraRetirada().format(FORMATO));
        });

        LocalDateTime dataHora = dto.dataHoraRetirada() != null ? dto.dataHoraRetirada() : LocalDateTime.now();
        Motorista motorista = motoristaService.buscarHabilitado(dto.motoristaId(), dataHora.toLocalDate());
        repository.findFirstByMotoristaIdAndDataHoraDevolucaoIsNull(motorista.getId()).ifPresent(aberta -> {
            throw new ConflitoException("O motorista " + motorista.getNome() + " ainda não devolveu o veículo "
                    + aberta.getVeiculo().getPlaca().formatada());
        });

        Long kmInicial = dto.kmInicial() != null ? dto.kmInicial() : veiculo.getKmAtual();
        if (kmInicial < veiculo.getKmAtual()) {
            throw new RegraNegocioException("O km inicial (" + kmInicial + ") não pode ser menor que o km atual do veículo ("
                    + veiculo.getKmAtual() + ")");
        }

        Viagem viagem = new Viagem();
        viagem.setVeiculo(veiculo);
        viagem.setMotorista(motorista);
        viagem.setDataHoraRetirada(dataHora);
        viagem.setKmInicial(kmInicial);
        viagem.setDestino(dto.destino());
        viagem.setFinalidade(dto.finalidade());
        veiculo.atualizarQuilometragem(kmInicial);
        return mapper.toResponseDTO(repository.save(viagem));
    }

    @Caching(evict = {
            @CacheEvict(value = "veiculos", allEntries = true),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    @Transactional
    public ViagemResponseDTO devolver(Long id, DevolucaoRequestDTO dto) {
        Viagem viagem = buscarEntidade(id);
        LocalDateTime dataHora = dto.dataHoraDevolucao() != null ? dto.dataHoraDevolucao() : LocalDateTime.now();
        viagem.devolver(dataHora, dto.kmFinal(), dto.observacao());
        return mapper.toResponseDTO(viagem);
    }

    /** Cancela uma retirada lançada por engano (só enquanto está em andamento). */
    @CacheEvict(value = "dashboard", allEntries = true)
    @Transactional
    public void cancelar(Long id) {
        Viagem viagem = buscarEntidade(id);
        if (!viagem.isEmAndamento()) {
            throw new RegraNegocioException("Só é possível cancelar uma viagem em andamento");
        }
        repository.delete(viagem);
    }

    private Viagem buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Viagem " + id + " não encontrada"));
    }
}
