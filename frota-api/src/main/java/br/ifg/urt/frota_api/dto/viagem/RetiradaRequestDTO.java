package br.ifg.urt.frota_api.dto.viagem;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record RetiradaRequestDTO(
        @Schema(example = "1") @NotNull(message = "O veículo é obrigatório") Long veiculoId,
        @Schema(example = "1") @NotNull(message = "O motorista é obrigatório") Long motoristaId,
        @Schema(description = "Se omitido, usa a data/hora atual", example = "2026-12-15T08:00:00")
        @PastOrPresent(message = "A retirada não pode estar no futuro") LocalDateTime dataHoraRetirada,
        @Schema(description = "Se omitido, usa o km atual do veículo", example = "35550") @PositiveOrZero Long kmInicial,
        @Schema(example = "Goiânia") @Size(max = 120) String destino,
        @Schema(example = "Entrega de mercadorias") @Size(max = 255) String finalidade
) {
}
