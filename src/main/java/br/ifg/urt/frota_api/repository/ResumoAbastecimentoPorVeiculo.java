package br.ifg.urt.frota_api.repository;

import java.math.BigDecimal;

/** Projeção agregada de abastecimentos de um veículo em um período. */
public interface ResumoAbastecimentoPorVeiculo {
    Long getVeiculoId();
    BigDecimal getTotal();
    BigDecimal getLitros();
    Long getKmMin();
    Long getKmMax();
    Long getKmPercorridos();
    BigDecimal getLitrosConsumidos();
}
