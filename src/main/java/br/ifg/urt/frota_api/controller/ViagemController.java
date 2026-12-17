package br.ifg.urt.frota_api.controller;

import br.ifg.urt.frota_api.assembler.ViagemModelAssembler;
import br.ifg.urt.frota_api.dto.viagem.DevolucaoRequestDTO;
import br.ifg.urt.frota_api.dto.viagem.RetiradaRequestDTO;
import br.ifg.urt.frota_api.dto.viagem.ViagemResponseDTO;
import br.ifg.urt.frota_api.service.ViagemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
@RequestMapping("/api/v1/viagens")
@Tag(name = "Viagens", description = "Retirada e devolução de veículos (quem pegou, quando e com quantos km)")
public class ViagemController {

    private final ViagemService service;
    private final ViagemModelAssembler assembler;
    private final PagedResourcesAssembler<ViagemResponseDTO> pagedAssembler;

    public ViagemController(ViagemService service, ViagemModelAssembler assembler,
                            PagedResourcesAssembler<ViagemResponseDTO> pagedAssembler) {
        this.service = service;
        this.assembler = assembler;
        this.pagedAssembler = pagedAssembler;
    }

    @GetMapping
    @Operation(summary = "Lista viagens (paginado)",
            description = "Tabela de retiradas e devoluções. Filtros opcionais: veiculoId, motoristaId, "
                    + "emAndamento=true (veículos fora agora) ou false (já devolvidos).")
    public ResponseEntity<PagedModel<EntityModel<ViagemResponseDTO>>> listar(
            @RequestParam(required = false) Long veiculoId,
            @RequestParam(required = false) Long motoristaId,
            @Parameter(description = "true = em andamento, false = finalizadas") @RequestParam(required = false) Boolean emAndamento,
            @ParameterObject @PageableDefault(size = 10, sort = "dataHoraRetirada", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(pagedAssembler.toModel(service.listar(veiculoId, motoristaId, emAndamento, pageable), assembler));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma viagem pelo ID")
    public ResponseEntity<EntityModel<ViagemResponseDTO>> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(service.buscarPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Registra a retirada de um veículo",
            description = "Abre uma viagem. Recusa veículo já em uso, inativo ou em manutenção, motorista com CNH "
                    + "vencida e motorista que ainda não devolveu outro veículo.")
    @ApiResponse(responseCode = "201", description = "Retirada registrada")
    @ApiResponse(responseCode = "409", description = "Veículo já em uso ou motorista com viagem aberta")
    @ApiResponse(responseCode = "422", description = "Veículo indisponível, CNH vencida ou km inválido")
    public ResponseEntity<EntityModel<ViagemResponseDTO>> retirar(@RequestBody @Valid RetiradaRequestDTO dto) {
        EntityModel<ViagemResponseDTO> model = assembler.toModel(service.retirar(dto));
        return ResponseEntity.created(model.getRequiredLink("self").toUri()).body(model);
    }

    @PatchMapping("/{id}/devolucao")
    @Operation(summary = "Registra a devolução do veículo",
            description = "Fecha a viagem com data/hora e km final, e atualiza o km do veículo.")
    public ResponseEntity<EntityModel<ViagemResponseDTO>> devolver(@PathVariable Long id,
                                                                   @RequestBody @Valid DevolucaoRequestDTO dto) {
        return ResponseEntity.ok(assembler.toModel(service.devolver(id, dto)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancela uma retirada lançada por engano (só em andamento)")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        service.cancelar(id);
        return ResponseEntity.noContent().build();
    }
}
