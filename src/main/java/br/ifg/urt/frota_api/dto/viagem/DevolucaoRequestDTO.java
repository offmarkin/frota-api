package br.ifg.urt.frota_api.dto.viagem;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record DevolucaoRequestDTO(
        @Schema(description = "Se omitido, usa a data/hora atual", example = "2026-12-15T18:30:00")
        @PastOrPresent(message = "A devolução não pode estar no futuro") LocalDateTime dataHoraDevolucao,
        @Schema(example = "35820") @NotNull(message = "O km final é obrigatório") @PositiveOrZero Long kmFinal,
        @Schema(example = "Pneu dianteiro calibrado") @Size(max = 500) String observacao
) {
}
