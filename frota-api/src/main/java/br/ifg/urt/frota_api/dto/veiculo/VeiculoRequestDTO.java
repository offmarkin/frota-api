package br.ifg.urt.frota_api.dto.veiculo;

import br.ifg.urt.frota_api.model.enums.TipoCombustivel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record VeiculoRequestDTO(
        @Schema(example = "ABC1D23") @NotBlank(message = "A placa é obrigatória") String placa,
        @Schema(example = "Volkswagen") @NotBlank @Size(max = 60) String marca,
        @Schema(example = "Saveiro 1.6") @NotBlank @Size(max = 60) String modelo,
        @Schema(example = "2022") @NotNull @Min(value = 1950, message = "Ano inválido") @Max(value = 2100, message = "Ano inválido") Integer ano,
        @Schema(example = "FLEX") @NotNull(message = "O tipo de combustível é obrigatório") TipoCombustivel combustivel,
        @Schema(example = "35000") @NotNull @PositiveOrZero(message = "A quilometragem não pode ser negativa") Long kmAtual
) {
}
