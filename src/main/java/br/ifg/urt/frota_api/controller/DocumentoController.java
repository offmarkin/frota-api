package br.ifg.urt.frota_api.controller;

import br.ifg.urt.frota_api.assembler.DocumentoModelAssembler;
import br.ifg.urt.frota_api.dto.documento.DocumentoRequestDTO;
import br.ifg.urt.frota_api.dto.documento.DocumentoResponseDTO;
import br.ifg.urt.frota_api.model.enums.TipoDocumento;
import br.ifg.urt.frota_api.service.DocumentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.PositiveOrZero;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/documentos")
@Tag(name = "Documentos", description = "CNH, licenciamento, seguro, IPVA e controle de vencimentos")
public class DocumentoController {

    private final DocumentoService service;
    private final DocumentoModelAssembler assembler;
    private final PagedResourcesAssembler<DocumentoResponseDTO> pagedAssembler;

    public DocumentoController(DocumentoService service, DocumentoModelAssembler assembler,
                               PagedResourcesAssembler<DocumentoResponseDTO> pagedAssembler) {
        this.service = service;
        this.assembler = assembler;
        this.pagedAssembler = pagedAssembler;
    }

    @GetMapping
    @Operation(summary = "Lista documentos (paginado)", description = "Filtros opcionais: tipo, veiculoId, motoristaId")
    public ResponseEntity<PagedModel<EntityModel<DocumentoResponseDTO>>> listar(
            @RequestParam(required = false) TipoDocumento tipo,
            @RequestParam(required = false) Long veiculoId,
            @RequestParam(required = false) Long motoristaId,
            @ParameterObject @PageableDefault(size = 10, sort = "dataVencimento") Pageable pageable) {
        return ResponseEntity.ok(pagedAssembler.toModel(service.listar(tipo, veiculoId, motoristaId, pageable), assembler));
    }

    @GetMapping("/vencimentos")
    @Operation(summary = "Documentos vencidos ou que vencem nos próximos X dias")
    public ResponseEntity<CollectionModel<EntityModel<DocumentoResponseDTO>>> vencimentos(
            @RequestParam(defaultValue = "30") @PositiveOrZero @Max(365) Integer dias) {
        return ResponseEntity.ok(assembler.toCollectionModel(service.vencimentos(dias == null ? 30 : dias)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um documento pelo ID")
    public ResponseEntity<EntityModel<DocumentoResponseDTO>> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(service.buscarPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Cadastra um documento",
            description = "CNH exige motoristaId; LICENCIAMENTO, SEGURO, IPVA e OUTRO exigem veiculoId. "
                    + "Para renovar, cadastre um novo documento: o antigo deixa de gerar alerta.")
    public ResponseEntity<EntityModel<DocumentoResponseDTO>> criar(@RequestBody @Valid DocumentoRequestDTO dto) {
        EntityModel<DocumentoResponseDTO> model = assembler.toModel(service.criar(dto));
        return ResponseEntity.created(model.getRequiredLink("self").toUri()).body(model);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um documento")
    public ResponseEntity<EntityModel<DocumentoResponseDTO>> atualizar(@PathVariable Long id,
                                                                       @RequestBody @Valid DocumentoRequestDTO dto) {
        return ResponseEntity.ok(assembler.toModel(service.atualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um documento")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
