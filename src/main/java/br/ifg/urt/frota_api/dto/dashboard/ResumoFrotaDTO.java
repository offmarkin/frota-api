package br.ifg.urt.frota_api.dto.dashboard;

public record ResumoFrotaDTO(
        long veiculosAtivos,
        long veiculosEmManutencao,
        long veiculosEmUso,
        long motoristasAtivos,
        long manutencoesVencidas,
        long manutencoesProximas,
        long documentosVencidos,
        long documentosAVencer
) {
}
