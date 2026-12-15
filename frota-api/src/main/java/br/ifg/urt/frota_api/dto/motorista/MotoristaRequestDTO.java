package br.ifg.urt.frota_api.dto.motorista;

import br.ifg.urt.frota_api.model.enums.CategoriaCnh;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record MotoristaRequestDTO(
        @Schema(example = "Maria Souza") @NotBlank @Size(max = 120) String nome,
        @Schema(example = "529.982.247-25") @NotBlank(message = "O CPF é obrigatório") String cpf,
        @Schema(example = "01234567890") @NotBlank @Pattern(regexp = "\\d{11}", message = "A CNH deve ter 11 dígitos") String cnhNumero,
        @Schema(example = "B") @NotNull CategoriaCnh cnhCategoria,
        @Schema(example = "(64) 99999-0000") @Size(max = 20) String telefone,
        @Schema(example = "maria@empresa.com") @Email @Size(max = 120) String email
) {
}
