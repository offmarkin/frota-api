package br.ifg.urt.frota_api.service;

import br.ifg.urt.frota_api.dto.documento.DocumentoRequestDTO;
import br.ifg.urt.frota_api.dto.documento.DocumentoResponseDTO;
import br.ifg.urt.frota_api.exception.RecursoNaoEncontradoException;
import br.ifg.urt.frota_api.exception.RegraNegocioException;
import br.ifg.urt.frota_api.mapper.DocumentoMapper;
import br.ifg.urt.frota_api.model.entity.Documento;
import br.ifg.urt.frota_api.model.enums.SituacaoVencimento;
import br.ifg.urt.frota_api.model.enums.TipoDocumento;
import br.ifg.urt.frota_api.repository.DocumentoRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DocumentoService {

    private final DocumentoRepository repository;
    private final DocumentoMapper mapper;
    private final VeiculoService veiculoService;
    private final MotoristaService motoristaService;

    public DocumentoService(DocumentoRepository repository, DocumentoMapper mapper,
                            VeiculoService veiculoService, MotoristaService motoristaService) {
        this.repository = repository;
        this.mapper = mapper;
        this.veiculoService = veiculoService;
        this.motoristaService = motoristaService;
    }

    @Transactional(readOnly = true)
    public Page<DocumentoResponseDTO> listar(TipoDocumento tipo, Long veiculoId, Long motoristaId, Pageable pageable) {
        Page<Documento> pagina;
        if (veiculoId != null) {
            pagina = repository.findByVeiculoId(veiculoId, pageable);
        } else if (motoristaId != null) {
            pagina = repository.findByMotoristaId(motoristaId, pageable);
        } else if (tipo != null) {
            pagina = repository.findByTipo(tipo, pageable);
        } else {
            pagina = repository.findAll(pageable);
        }
        return pagina.map(mapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public DocumentoResponseDTO buscarPorId(Long id) {
        return mapper.toResponseDTO(buscarEntidade(id));
    }

    @CacheEvict(value = "dashboard", allEntries = true)
    @Transactional
    public DocumentoResponseDTO criar(DocumentoRequestDTO dto) {
        Documento documento = mapper.toEntity(dto);
        vincularDono(documento, dto);
        return mapper.toResponseDTO(repository.save(documento));
    }

    @CacheEvict(value = "dashboard", allEntries = true)
    @Transactional
    public DocumentoResponseDTO atualizar(Long id, DocumentoRequestDTO dto) {
        Documento documento = buscarEntidade(id);
        mapper.updateEntity(dto, documento);
        vincularDono(documento, dto);
        return mapper.toResponseDTO(documento);
    }

    @CacheEvict(value = "dashboard", allEntries = true)
    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarEntidade(id));
    }

    /** Documentos vencidos ou que vencem nos próximos {@code dias} dias (só a versão mais recente de cada). */
    @Transactional(readOnly = true)
    public List<DocumentoResponseDTO> vencimentos(int dias) {
        LocalDate hoje = LocalDate.now();
        return repository.findVigentes().stream()
                .filter(d -> d.situacao(hoje, dias) != SituacaoVencimento.EM_DIA)
                .map(mapper::toResponseDTO)
                .toList();
    }

    /** Regra: CNH pertence a um motorista; licenciamento, seguro, IPVA etc. pertencem a um veículo. */
    private void vincularDono(Documento documento, DocumentoRequestDTO dto) {
        if (dto.tipo() == TipoDocumento.CNH) {
            if (dto.motoristaId() == null || dto.veiculoId() != null) {
                throw new RegraNegocioException("Documento do tipo CNH deve ter motoristaId (e não veiculoId)");
            }
            documento.setMotorista(motoristaService.buscarEntidade(dto.motoristaId()));
            documento.setVeiculo(null);
        } else {
            if (dto.veiculoId() == null || dto.motoristaId() != null) {
                throw new RegraNegocioException("Documento do tipo " + dto.tipo() + " deve ter veiculoId (e não motoristaId)");
            }
            documento.setVeiculo(veiculoService.buscarEntidade(dto.veiculoId()));
            documento.setMotorista(null);
        }
    }

    private Documento buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Documento " + id + " não encontrado"));
    }
}
