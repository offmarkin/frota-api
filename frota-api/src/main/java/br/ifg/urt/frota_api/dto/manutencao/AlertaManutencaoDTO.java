package br.ifg.urt.frota_api.dto.manutencao;

import br.ifg.urt.frota_api.model.enums.SituacaoVencimento;

import java.time.LocalDate;

/** Alerta de manutenção: vence por km ou por data, o que acontecer primeiro. */
public record AlertaManutencaoDTO(
        Long manutencaoId,
        Long veiculoId,
        String placa,
        String servico,
        Long kmAtual,
        Long proximaKm,
        Long kmRestantes,
        LocalDate proximaData,
        Long diasRestantes,
        SituacaoVencimento situacao,
        String motivo
) {
}
