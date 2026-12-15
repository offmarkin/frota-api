package br.ifg.urt.frota_api.dto.dashboard;

import java.math.BigDecimal;

public record CustoVeiculoDTO(
        Long veiculoId,
        String placa,
        String modelo,
        BigDecimal custoCombustivel,
        BigDecimal custoManutencao,
        BigDecimal custoDocumentos,
        BigDecimal custoTotal,
        BigDecimal litros,
        Long kmRodados,
        BigDecimal consumoMedioKmL,
        BigDecimal custoPorKm
) {
}
