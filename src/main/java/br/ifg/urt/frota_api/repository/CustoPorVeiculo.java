package br.ifg.urt.frota_api.repository;

import java.math.BigDecimal;

/** Projeção usada nas consultas agregadas do dashboard. */
public interface CustoPorVeiculo {
    Long getVeiculoId();
    BigDecimal getTotal();
}
