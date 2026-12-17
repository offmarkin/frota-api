package br.ifg.urt.frota_api.controller;

import br.ifg.urt.frota_api.assembler.AbastecimentoModelAssembler;
import br.ifg.urt.frota_api.dto.abastecimento.AbastecimentoRequestDTO;
import br.ifg.urt.frota_api.dto.abastecimento.AbastecimentoResponseDTO;
import br.ifg.urt.frota_api.service.AbastecimentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/abastecimentos")
@Tag(name = "Abastecimentos", description = "Registro de abastecimentos e cálculo de consumo (km/l)")
public class AbastecimentoController {

    private final AbastecimentoService service;
    private final AbastecimentoModelAssembler assembler;
    private final PagedResourcesAssembler<AbastecimentoResponseDTO> pagedAssembler;

    public AbastecimentoController(AbastecimentoService service, AbastecimentoModelAssembler assembler,
                                   PagedResourcesAssembler<AbastecimentoResponseDTO> pagedAssembler) {
        this.service = service;
        this.assembler = assembler;
        this.pagedAssembler = pagedAssembler;
    }

    @GetMapping
    @Operation(summary = "Lista abastecimentos (paginado)", description = "Filtro opcional ?veiculoId=1")
    public ResponseEntity<PagedModel<EntityModel<AbastecimentoResponseDTO>>> listar(
            @RequestParam(required = false) Long veiculoId,
            @ParameterObject @PageableDefault(size = 10, sort = "data", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(pagedAssembler.toModel(service.listar(veiculoId, pageable), assembler));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um abastecimento pelo ID")
    public ResponseEntity<EntityModel<AbastecimentoResponseDTO>> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(service.buscarPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Registra um abastecimento",
            description = "Atualiza o km do veículo e calcula o consumo (km/l) quando o tanque é completado "
                    + "e existe um tanque cheio anterior.")
    @ApiResponse(responseCode = "201", description = "Abastecimento registrado")
    @ApiResponse(responseCode = "422", description = "Km menor que o último registrado ou veículo inativo")
    public ResponseEntity<EntityModel<AbastecimentoResponseDTO>> registrar(@RequestBody @Valid AbastecimentoRequestDTO dto) {
        EntityModel<AbastecimentoResponseDTO> model = assembler.toModel(service.registrar(dto));
        return ResponseEntity.created(model.getRequiredLink("self").toUri()).body(model);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um abastecimento (somente o mais recente do veículo)")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
