package br.ifg.urt.frota_api.dto.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DashboardCustosDTO(
        LocalDate inicio,
        LocalDate fim,
        BigDecimal custoTotalFrota,
        BigDecimal custoCombustivel,
        BigDecimal custoManutencao,
        BigDecimal custoDocumentos,
        List<CustoVeiculoDTO> veiculos
) {
}
