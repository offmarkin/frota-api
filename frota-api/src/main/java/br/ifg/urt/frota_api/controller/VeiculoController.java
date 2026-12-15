package br.ifg.urt.frota_api.controller;

import br.ifg.urt.frota_api.assembler.VeiculoModelAssembler;
import br.ifg.urt.frota_api.dto.veiculo.VeiculoRequestDTO;
import br.ifg.urt.frota_api.dto.veiculo.VeiculoResponseDTO;
import br.ifg.urt.frota_api.dto.veiculo.VeiculoStatusRequestDTO;
import br.ifg.urt.frota_api.model.enums.StatusVeiculo;
import br.ifg.urt.frota_api.service.VeiculoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
@RequestMapping("/api/v1/veiculos")
@Tag(name = "Veículos", description = "Cadastro e consulta de veículos da frota")
public class VeiculoController {

    private final VeiculoService service;
    private final VeiculoModelAssembler assembler;
    private final PagedResourcesAssembler<VeiculoResponseDTO> pagedAssembler;

    public VeiculoController(VeiculoService service, VeiculoModelAssembler assembler,
                             PagedResourcesAssembler<VeiculoResponseDTO> pagedAssembler) {
        this.service = service;
        this.assembler = assembler;
        this.pagedAssembler = pagedAssembler;
    }

    @GetMapping
    @Operation(summary = "Lista veículos (paginado)", description = "Filtro opcional por status. Ex.: ?status=ATIVO&page=0&size=10&sort=modelo")
    public ResponseEntity<PagedModel<EntityModel<VeiculoResponseDTO>>> listar(
            @RequestParam(required = false) StatusVeiculo status,
            @ParameterObject @PageableDefault(size = 10, sort = "modelo") Pageable pageable) {
        return ResponseEntity.ok(pagedAssembler.toModel(service.listar(status, pageable), assembler));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um veículo pelo ID")
    @ApiResponse(responseCode = "200", description = "Veículo encontrado")
    @ApiResponse(responseCode = "404", description = "Veículo não encontrado")
    public ResponseEntity<EntityModel<VeiculoResponseDTO>> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(service.buscarPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Cadastra um veículo")
    @ApiResponse(responseCode = "201", description = "Veículo criado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos (ex.: placa fora do padrão)")
    @ApiResponse(responseCode = "409", description = "Placa já cadastrada")
    public ResponseEntity<EntityModel<VeiculoResponseDTO>> criar(@RequestBody @Valid VeiculoRequestDTO dto) {
        EntityModel<VeiculoResponseDTO> model = assembler.toModel(service.criar(dto));
        return ResponseEntity.created(model.getRequiredLink("self").toUri()).body(model);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza os dados de um veículo")
    public ResponseEntity<EntityModel<VeiculoResponseDTO>> atualizar(@PathVariable Long id,
                                                                     @RequestBody @Valid VeiculoRequestDTO dto) {
        return ResponseEntity.ok(assembler.toModel(service.atualizar(id, dto)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Altera o status (ATIVO, EM_MANUTENCAO, INATIVO)")
    public ResponseEntity<EntityModel<VeiculoResponseDTO>> alterarStatus(@PathVariable Long id,
                                                                         @RequestBody @Valid VeiculoStatusRequestDTO dto) {
        return ResponseEntity.ok(assembler.toModel(service.alterarStatus(id, dto.status())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Inativa um veículo (exclusão lógica, mantém o histórico)")
    @ApiResponse(responseCode = "204", description = "Veículo inativado")
    public ResponseEntity<Void> inativar(@Parameter(description = "ID do veículo") @PathVariable Long id) {
        service.inativar(id);
        return ResponseEntity.noContent().build();
    }
}
