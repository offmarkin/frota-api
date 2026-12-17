package br.ifg.urt.frota_api.controller;

import br.ifg.urt.frota_api.dto.dashboard.DashboardCustosDTO;
import br.ifg.urt.frota_api.dto.dashboard.ResumoFrotaDTO;
import br.ifg.urt.frota_api.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/dashboard")
@Tag(name = "Dashboard", description = "Indicadores e custos da frota")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/custos")
    @Operation(summary = "Custos por veículo no período",
            description = "Combustível + manutenção + documentos, consumo médio e custo por km. "
                    + "Padrão: do primeiro dia do mês atual até hoje.")
    public ResponseEntity<DashboardCustosDTO> custos(
            @Parameter(example = "2026-01-01") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @Parameter(example = "2026-12-31") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        LocalDate hoje = LocalDate.now();
        LocalDate de = inicio != null ? inicio : hoje.withDayOfMonth(1);
        LocalDate ate = fim != null ? fim : hoje;
        return ResponseEntity.ok(service.custos(de, ate));
    }

    @GetMapping("/resumo")
    @Operation(summary = "Resumo da frota (cards do topo)",
            description = "Veículos ativos, alertas de manutenção e documentos vencidos/a vencer.")
    public ResponseEntity<ResumoFrotaDTO> resumo() {
        return ResponseEntity.ok(service.resumo());
    }
}
