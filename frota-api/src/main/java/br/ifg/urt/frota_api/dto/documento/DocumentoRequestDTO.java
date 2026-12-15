package br.ifg.urt.frota_api.dto.documento;

import br.ifg.urt.frota_api.model.enums.TipoDocumento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DocumentoRequestDTO(
        @Schema(example = "SEGURO") @NotNull TipoDocumento tipo,
        @Schema(example = "APL-998877") @Size(max = 60) String numero,
        @Schema(example = "2026-01-10") @NotNull LocalDate dataEmissao,
        @Schema(example = "2027-01-10") @NotNull LocalDate dataVencimento,
        @Schema(example = "2800.00") @PositiveOrZero @Digits(integer = 9, fraction = 2) BigDecimal valor,
        @Schema(description = "Obrigatório para LICENCIAMENTO, SEGURO, IPVA e OUTRO", example = "1") Long veiculoId,
        @Schema(description = "Obrigatório para CNH") Long motoristaId,
        @Size(max = 500) String observacao
) {
    @AssertTrue(message = "A data de vencimento deve ser posterior à data de emissão")
    @Schema(hidden = true)
    public boolean isPeriodoValido() {
        return dataEmissao == null || dataVencimento == null || dataVencimento.isAfter(dataEmissao);
    }
}
