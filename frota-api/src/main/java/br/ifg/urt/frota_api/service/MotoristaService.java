package br.ifg.urt.frota_api.service;

import br.ifg.urt.frota_api.dto.motorista.MotoristaRequestDTO;
import br.ifg.urt.frota_api.dto.motorista.MotoristaResponseDTO;
import br.ifg.urt.frota_api.exception.ConflitoException;
import br.ifg.urt.frota_api.exception.RecursoNaoEncontradoException;
import br.ifg.urt.frota_api.exception.RegraNegocioException;
import br.ifg.urt.frota_api.mapper.MotoristaMapper;
import br.ifg.urt.frota_api.model.entity.Documento;
import br.ifg.urt.frota_api.model.entity.Motorista;
import br.ifg.urt.frota_api.model.enums.TipoDocumento;
import br.ifg.urt.frota_api.model.vo.Cpf;
import br.ifg.urt.frota_api.repository.DocumentoRepository;
import br.ifg.urt.frota_api.repository.MotoristaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class MotoristaService {

    private final MotoristaRepository repository;
    private final MotoristaMapper mapper;
    private final DocumentoRepository documentoRepository;
    private final int toleranciaCnhDias;

    public MotoristaService(MotoristaRepository repository, MotoristaMapper mapper,
                            DocumentoRepository documentoRepository,
                            @Value("${app.cnh.tolerancia-dias:0}") int toleranciaCnhDias) {
        this.repository = repository;
        this.mapper = mapper;
        this.documentoRepository = documentoRepository;
        this.toleranciaCnhDias = toleranciaCnhDias;
    }

    @Transactional(readOnly = true)
    public Page<MotoristaResponseDTO> listar(Boolean ativo, Pageable pageable) {
        Page<Motorista> pagina = ativo == null
                ? repository.findAll(pageable)
                : repository.findByAtivo(ativo, pageable);
        return pagina.map(mapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public MotoristaResponseDTO buscarPorId(Long id) {
        return mapper.toResponseDTO(buscarEntidade(id));
    }

    @CacheEvict(value = "dashboard", allEntries = true)
    @Transactional
    public MotoristaResponseDTO criar(MotoristaRequestDTO dto) {
        Motorista motorista = mapper.toEntity(dto); // o VO Cpf valida aqui
        if (repository.existsByCpfValor(motorista.getCpf().valor())) {
            throw new ConflitoException("Já existe um motorista com esse CPF");
        }
        if (repository.existsByCnhNumero(dto.cnhNumero())) {
            throw new ConflitoException("Já existe um motorista com essa CNH");
        }
        return mapper.toResponseDTO(repository.save(motorista));
    }

    @CacheEvict(value = "dashboard", allEntries = true)
    @Transactional
    public MotoristaResponseDTO atualizar(Long id, MotoristaRequestDTO dto) {
        Motorista motorista = buscarEntidade(id);
        if (repository.existsByCpfValorAndIdNot(new Cpf(dto.cpf()).valor(), id)) {
            throw new ConflitoException("Já existe outro motorista com esse CPF");
        }
        if (repository.existsByCnhNumeroAndIdNot(dto.cnhNumero(), id)) {
            throw new ConflitoException("Já existe outro motorista com essa CNH");
        }
        mapper.updateEntity(dto, motorista);
        return mapper.toResponseDTO(motorista);
    }

    /** Exclusão lógica (desligamento). */
    @CacheEvict(value = "dashboard", allEntries = true)
    @Transactional
    public void inativar(Long id) {
        buscarEntidade(id).setAtivo(false);
    }

    @Transactional(readOnly = true)
    public Motorista buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Motorista " + id + " não encontrado"));
    }

    public Motorista buscarEntidadeAtiva(Long id) {
        Motorista motorista = buscarEntidade(id);
        if (!motorista.isAtivo()) {
            throw new RegraNegocioException("O motorista " + motorista.getNome() + " está inativo");
        }
        return motorista;
    }

    /**
     * Regra: só pode ser vinculado a um abastecimento (ou viagem, no futuro) o motorista ativo
     * que tenha CNH cadastrada e válida na data informada. A tolerância em dias é configurável
     * em app.cnh.tolerancia-dias (o CTB só considera infração após 30 dias de vencida).
     */
    public Motorista buscarHabilitado(Long id, LocalDate data) {
        Motorista motorista = buscarEntidadeAtiva(id);
        Documento cnh = documentoRepository
                .findFirstByMotoristaIdAndTipoOrderByDataVencimentoDesc(id, TipoDocumento.CNH)
                .orElseThrow(() -> new RegraNegocioException(
                        "O motorista " + motorista.getNome() + " não tem CNH cadastrada em documentos"));
        if (cnh.getDataVencimento().plusDays(toleranciaCnhDias).isBefore(data)) {
            throw new RegraNegocioException("A CNH do motorista " + motorista.getNome() + " venceu em "
                    + cnh.getDataVencimento().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    + ". Renove a CNH antes de lançar novos registros para ele.");
        }
        return motorista;
    }
}
