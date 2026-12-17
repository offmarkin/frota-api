package br.ifg.urt.frota_api.dto.abastecimento;

import br.ifg.urt.frota_api.model.enums.TipoCombustivel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AbastecimentoRequestDTO(
        @Schema(example = "1") @NotNull(message = "O veículo é obrigatório") Long veiculoId,
        @Schema(example = "1") Long motoristaId,
        @Schema(example = "2026-12-10") @NotNull @PastOrPresent(message = "A data não pode estar no futuro") LocalDate data,
        @Schema(example = "35450") @NotNull @Positive Long km,
        @Schema(example = "40.5") @NotNull @Positive @Digits(integer = 6, fraction = 3) BigDecimal litros,
        @Schema(example = "245.03") @NotNull @Positive @Digits(integer = 9, fraction = 2) BigDecimal valorTotal,
        @Schema(description = "Se omitido, usa o combustível do veículo", example = "GASOLINA") TipoCombustivel combustivel,
        @Schema(description = "Tanque completado? Necessário para calcular o consumo", example = "true") @NotNull Boolean tanqueCheio,
        @Schema(example = "Posto Central") @Size(max = 120) String posto
) {
}
