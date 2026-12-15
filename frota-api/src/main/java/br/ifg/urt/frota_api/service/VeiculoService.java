package br.ifg.urt.frota_api.service;

import br.ifg.urt.frota_api.dto.veiculo.VeiculoRequestDTO;
import br.ifg.urt.frota_api.dto.veiculo.VeiculoResponseDTO;
import br.ifg.urt.frota_api.exception.ConflitoException;
import br.ifg.urt.frota_api.exception.RecursoNaoEncontradoException;
import br.ifg.urt.frota_api.exception.RegraNegocioException;
import br.ifg.urt.frota_api.mapper.VeiculoMapper;
import br.ifg.urt.frota_api.model.entity.Veiculo;
import br.ifg.urt.frota_api.model.enums.StatusVeiculo;
import br.ifg.urt.frota_api.model.vo.Placa;
import br.ifg.urt.frota_api.repository.VeiculoRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VeiculoService {

    private final VeiculoRepository repository;
    private final VeiculoMapper mapper;

    public VeiculoService(VeiculoRepository repository, VeiculoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<VeiculoResponseDTO> listar(StatusVeiculo status, Pageable pageable) {
        Page<Veiculo> pagina = status == null
                ? repository.findAll(pageable)
                : repository.findByStatus(status, pageable);
        return pagina.map(mapper::toResponseDTO);
    }

    @Cacheable(value = "veiculos", key = "#id")
    @Transactional(readOnly = true)
    public VeiculoResponseDTO buscarPorId(Long id) {
        return mapper.toResponseDTO(buscarEntidade(id));
    }

    @CacheEvict(value = "dashboard", allEntries = true)
    @Transactional
    public VeiculoResponseDTO criar(VeiculoRequestDTO dto) {
        Veiculo veiculo = mapper.toEntity(dto); // o VO Placa valida e normaliza aqui
        if (repository.existsByPlacaValor(veiculo.getPlaca().valor())) {
            throw new ConflitoException("Já existe um veículo com a placa " + veiculo.getPlaca().formatada());
        }
        return mapper.toResponseDTO(repository.save(veiculo));
    }

    @Caching(evict = {
            @CacheEvict(value = "veiculos", key = "#id"),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    @Transactional
    public VeiculoResponseDTO atualizar(Long id, VeiculoRequestDTO dto) {
        Veiculo veiculo = buscarEntidade(id);
        String placa = new Placa(dto.placa()).valor();
        if (repository.existsByPlacaValorAndIdNot(placa, id)) {
            throw new ConflitoException("Já existe outro veículo com essa placa");
        }
        mapper.updateEntity(dto, veiculo);
        // Permite corrigir o km para cima; para baixo seria fraude/erro de digitação
        veiculo.atualizarQuilometragem(dto.kmAtual());
        return mapper.toResponseDTO(veiculo);
    }

    @Caching(evict = {
            @CacheEvict(value = "veiculos", key = "#id"),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    @Transactional
    public VeiculoResponseDTO alterarStatus(Long id, StatusVeiculo status) {
        Veiculo veiculo = buscarEntidade(id);
        veiculo.setStatus(status);
        return mapper.toResponseDTO(veiculo);
    }

    /** Exclusão lógica: mantém o histórico de abastecimentos/manutenções/custos. */
    @Caching(evict = {
            @CacheEvict(value = "veiculos", key = "#id"),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    @Transactional
    public void inativar(Long id) {
        buscarEntidade(id).setStatus(StatusVeiculo.INATIVO);
    }

    @Transactional(readOnly = true)
    public Veiculo buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo " + id + " não encontrado"));
    }

    /** Usado por abastecimentos/manutenções: não deixa lançar nada em veículo inativo. */
    public Veiculo buscarEntidadeAtiva(Long id) {
        Veiculo veiculo = buscarEntidade(id);
        if (!veiculo.isAtivo()) {
            throw new RegraNegocioException("O veículo " + veiculo.getPlaca().formatada() + " está inativo");
        }
        return veiculo;
    }
}
