package br.ifg.urt.frota_api.controller;

import br.ifg.urt.frota_api.assembler.MotoristaModelAssembler;
import br.ifg.urt.frota_api.dto.motorista.MotoristaRequestDTO;
import br.ifg.urt.frota_api.dto.motorista.MotoristaResponseDTO;
import br.ifg.urt.frota_api.service.MotoristaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/motoristas")
@Tag(name = "Motoristas", description = "Cadastro de motoristas")
public class MotoristaController {

    private final MotoristaService service;
    private final MotoristaModelAssembler assembler;
    private final PagedResourcesAssembler<MotoristaResponseDTO> pagedAssembler;

    public MotoristaController(MotoristaService service, MotoristaModelAssembler assembler,
                               PagedResourcesAssembler<MotoristaResponseDTO> pagedAssembler) {
        this.service = service;
        this.assembler = assembler;
        this.pagedAssembler = pagedAssembler;
    }

    @GetMapping
    @Operation(summary = "Lista motoristas (paginado)", description = "Filtro opcional ?ativo=true|false")
    public ResponseEntity<PagedModel<EntityModel<MotoristaResponseDTO>>> listar(
            @RequestParam(required = false) Boolean ativo,
            @ParameterObject @PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(pagedAssembler.toModel(service.listar(ativo, pageable), assembler));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um motorista pelo ID")
    public ResponseEntity<EntityModel<MotoristaResponseDTO>> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(service.buscarPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Cadastra um motorista")
    @ApiResponse(responseCode = "201", description = "Motorista criado")
    @ApiResponse(responseCode = "409", description = "CPF ou CNH já cadastrados")
    public ResponseEntity<EntityModel<MotoristaResponseDTO>> criar(@RequestBody @Valid MotoristaRequestDTO dto) {
        EntityModel<MotoristaResponseDTO> model = assembler.toModel(service.criar(dto));
        return ResponseEntity.created(model.getRequiredLink("self").toUri()).body(model);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um motorista")
    public ResponseEntity<EntityModel<MotoristaResponseDTO>> atualizar(@PathVariable Long id,
                                                                       @RequestBody @Valid MotoristaRequestDTO dto) {
        return ResponseEntity.ok(assembler.toModel(service.atualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Inativa um motorista (exclusão lógica)")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        service.inativar(id);
        return ResponseEntity.noContent().build();
    }
}
