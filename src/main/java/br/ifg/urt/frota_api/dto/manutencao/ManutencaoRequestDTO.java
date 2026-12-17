package br.ifg.urt.frota_api.dto.manutencao;

import br.ifg.urt.frota_api.model.enums.TipoManutencao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ManutencaoRequestDTO(
        @Schema(example = "1") @NotNull Long veiculoId,
        @Schema(example = "PREVENTIVA") @NotNull TipoManutencao tipo,
        @Schema(example = "Troca de óleo") @NotBlank @Size(max = 80) String servico,
        @Schema(example = "Óleo 5W30 + filtro") @Size(max = 500) String descricao,
        @Schema(example = "2026-12-01") @NotNull @PastOrPresent LocalDate data,
        @Schema(example = "35000") @NotNull @PositiveOrZero Long km,
        @Schema(example = "320.00") @NotNull @PositiveOrZero @Digits(integer = 9, fraction = 2) BigDecimal custo,
        @Schema(example = "Oficina do João") @Size(max = 120) String oficina,
        @Schema(description = "Próxima revisão daqui a X km (opcional)", example = "10000") @Positive Long intervaloKm,
        @Schema(description = "Próxima revisão daqui a Y meses (opcional)", example = "6") @Positive @Max(120) Integer intervaloMeses
) {
}
