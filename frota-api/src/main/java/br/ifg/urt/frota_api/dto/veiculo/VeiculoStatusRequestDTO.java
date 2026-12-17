package br.ifg.urt.frota_api.dto.veiculo;

import br.ifg.urt.frota_api.model.enums.StatusVeiculo;
import jakarta.validation.constraints.NotNull;

public record VeiculoStatusRequestDTO(@NotNull StatusVeiculo status) {
}
