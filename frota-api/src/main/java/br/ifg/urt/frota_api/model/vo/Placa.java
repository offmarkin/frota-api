package br.ifg.urt.frota_api.model.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Value Object: placa de veículo. Aceita o padrão antigo (ABC1234) e o Mercosul (ABC1D23).
 * Normaliza (maiúsculas, sem hífen/espaço) e se autovalida na criação.
 */
@Embeddable
public record Placa(
        @Column(name = "placa", nullable = false, unique = true, length = 7)
        String valor
) {
    private static final String REGEX = "^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$";

    public Placa {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("A placa é obrigatória");
        }
        valor = valor.toUpperCase().replaceAll("[^A-Z0-9]", "");
        if (!valor.matches(REGEX)) {
            throw new IllegalArgumentException("Placa inválida: use o formato ABC1234 ou ABC1D23 (Mercosul)");
        }
    }

    public boolean isMercosul() {
        return Character.isLetter(valor.charAt(4));
    }

    /** ABC-1234 no padrão antigo, ABC1D23 no Mercosul. */
    public String formatada() {
        return isMercosul() ? valor : valor.substring(0, 3) + "-" + valor.substring(3);
    }
}
