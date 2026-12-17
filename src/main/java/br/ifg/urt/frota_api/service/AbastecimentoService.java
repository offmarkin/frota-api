package br.ifg.urt.frota_api.service;

import br.ifg.urt.frota_api.dto.abastecimento.AbastecimentoRequestDTO;
import br.ifg.urt.frota_api.dto.abastecimento.AbastecimentoResponseDTO;
import br.ifg.urt.frota_api.exception.RecursoNaoEncontradoException;
import br.ifg.urt.frota_api.exception.RegraNegocioException;
import br.ifg.urt.frota_api.mapper.AbastecimentoMapper;
import br.ifg.urt.frota_api.model.entity.Abastecimento;
import br.ifg.urt.frota_api.model.entity.Veiculo;
import br.ifg.urt.frota_api.repository.AbastecimentoRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AbastecimentoService {

    private final AbastecimentoRepository repository;
    private final AbastecimentoMapper mapper;
    private final VeiculoService veiculoService;
    private final MotoristaService motoristaService;

    public AbastecimentoService(AbastecimentoRepository repository, AbastecimentoMapper mapper,
                                VeiculoService veiculoService, MotoristaService motoristaService) {
        this.repository = repository;
        this.mapper = mapper;
        this.veiculoService = veiculoService;
        this.motoristaService = motoristaService;
    }

    @Transactional(readOnly = true)
    public Page<AbastecimentoResponseDTO> listar(Long veiculoId, Pageable pageable) {
        Page<Abastecimento> pagina = veiculoId == null
                ? repository.findAll(pageable)
                : repository.findByVeiculoId(veiculoId, pageable);
        return pagina.map(mapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public AbastecimentoResponseDTO buscarPorId(Long id) {
        return mapper.toResponseDTO(buscarEntidade(id));
    }

    /**
     * Registra o abastecimento e calcula o consumo (km/l) pelo método do tanque cheio:
     * consumo = (km atual - km do último tanque cheio) / (litros dos parciais no meio + litros deste).
     * Só é possível calcular quando este abastecimento também completou o tanque.
     */
    @Caching(evict = {
            @CacheEvict(value = "veiculos", key = "#dto.veiculoId()"),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    @Transactional
    public AbastecimentoResponseDTO registrar(AbastecimentoRequestDTO dto) {
        Veiculo veiculo = veiculoService.buscarEntidadeAtiva(dto.veiculoId());

        repository.findUltimoKm(veiculo.getId()).ifPresent(ultimoKm -> {
            if (dto.km() <= ultimoKm) {
                throw new RegraNegocioException("O km informado (" + dto.km()
                        + ") deve ser maior que o do último abastecimento (" + ultimoKm + ")");
            }
        });

        Abastecimento abastecimento = mapper.toEntity(dto);
        abastecimento.setVeiculo(veiculo);
        if (dto.motoristaId() != null) {
            abastecimento.setMotorista(motoristaService.buscarHabilitado(dto.motoristaId(), dto.data()));
        }
        if (abastecimento.getCombustivel() == null) {
            abastecimento.setCombustivel(veiculo.getCombustivel());
        }

        if (abastecimento.isTanqueCheio()) {
            repository.findFirstByVeiculoIdAndTanqueCheioTrueAndKmLessThanOrderByKmDesc(veiculo.getId(), dto.km())
                    .ifPresent(anterior -> {
                        BigDecimal litrosParciais = repository.somarLitrosEntre(veiculo.getId(), anterior.getKm(), dto.km());
                        abastecimento.registrarConsumo(dto.km() - anterior.getKm(), litrosParciais.add(dto.litros()));
                    });
        }

        veiculo.atualizarQuilometragem(dto.km());
        return mapper.toResponseDTO(repository.save(abastecimento));
    }

    /** Só permite excluir o último abastecimento do veículo, para não quebrar o cálculo de consumo. */
    @Caching(evict = {
            @CacheEvict(value = "veiculos", allEntries = true),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    @Transactional
    public void excluir(Long id) {
        Abastecimento abastecimento = buscarEntidade(id);
        Long ultimoKm = repository.findUltimoKm(abastecimento.getVeiculo().getId()).orElse(abastecimento.getKm());
        if (!abastecimento.getKm().equals(ultimoKm)) {
            throw new RegraNegocioException("Só é possível excluir o abastecimento mais recente do veículo");
        }
        repository.delete(abastecimento);
    }

    private Abastecimento buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Abastecimento " + id + " não encontrado"));
    }
}
