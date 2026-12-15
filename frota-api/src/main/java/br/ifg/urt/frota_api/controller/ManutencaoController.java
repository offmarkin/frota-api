package br.ifg.urt.frota_api.controller;

import br.ifg.urt.frota_api.assembler.ManutencaoModelAssembler;
import br.ifg.urt.frota_api.dto.manutencao.AlertaManutencaoDTO;
import br.ifg.urt.frota_api.dto.manutencao.ManutencaoRequestDTO;
import br.ifg.urt.frota_api.dto.manutencao.ManutencaoResponseDTO;
import br.ifg.urt.frota_api.service.ManutencaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.PositiveOrZero;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/manutencoes")
@Tag(name = "Manutenções", description = "Registro de manutenções e alertas por km ou data")
public class ManutencaoController {

    private final ManutencaoService service;
    private final ManutencaoModelAssembler assembler;
    private final PagedResourcesAssembler<ManutencaoResponseDTO> pagedAssembler;

    public ManutencaoController(ManutencaoService service, ManutencaoModelAssembler assembler,
                                PagedResourcesAssembler<ManutencaoResponseDTO> pagedAssembler) {
        this.service = service;
        this.assembler = assembler;
        this.pagedAssembler = pagedAssembler;
    }

    @GetMapping
    @Operation(summary = "Lista manutenções (paginado)", description = "Filtro opcional ?veiculoId=1")
    public ResponseEntity<PagedModel<EntityModel<ManutencaoResponseDTO>>> listar(
            @RequestParam(required = false) Long veiculoId,
            @ParameterObject @PageableDefault(size = 10, sort = "data", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(pagedAssembler.toModel(service.listar(veiculoId, pageable), assembler));
    }

    @GetMapping("/alertas")
    @Operation(summary = "Alertas de manutenção (vencidas e próximas)",
            description = "Considera a revisão mais recente de cada serviço por veículo. "
                    + "Dispara por km OU por data, o que vier primeiro.")
    public ResponseEntity<List<AlertaManutencaoDTO>> alertas(
            @Parameter(description = "Avisar quando faltar até X km") @RequestParam(defaultValue = "500") @PositiveOrZero Long antecedenciaKm,
            @Parameter(description = "Avisar quando faltar até X dias") @RequestParam(defaultValue = "15") @PositiveOrZero @Max(365) Integer antecedenciaDias) {
        long km = antecedenciaKm == null ? 500 : antecedenciaKm;
        int dias = antecedenciaDias == null ? 15 : antecedenciaDias;
        return ResponseEntity.ok(service.alertas(km, dias));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma manutenção pelo ID")
    public ResponseEntity<EntityModel<ManutencaoResponseDTO>> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(service.buscarPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Registra uma manutenção",
            description = "Informe intervaloKm e/ou intervaloMeses para agendar a próxima revisão (gera alerta).")
    public ResponseEntity<EntityModel<ManutencaoResponseDTO>> registrar(@RequestBody @Valid ManutencaoRequestDTO dto) {
        EntityModel<ManutencaoResponseDTO> model = assembler.toModel(service.registrar(dto));
        return ResponseEntity.created(model.getRequiredLink("self").toUri()).body(model);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma manutenção")
    public ResponseEntity<EntityModel<ManutencaoResponseDTO>> atualizar(@PathVariable Long id,
                                                                        @RequestBody @Valid ManutencaoRequestDTO dto) {
        return ResponseEntity.ok(assembler.toModel(service.atualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui uma manutenção")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
