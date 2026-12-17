package br.ifg.urt.frota_api.model.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Value Object: CPF com validação dos dígitos verificadores. Guarda apenas os 11 dígitos. */
@Embeddable
public record Cpf(
        @Column(name = "cpf", nullable = false, unique = true, length = 11)
        String valor
) {
    public Cpf {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O CPF é obrigatório");
        }
        valor = valor.replaceAll("\\D", "");
        if (!valido(valor)) {
            throw new IllegalArgumentException("CPF inválido");
        }
    }

    private static boolean valido(String cpf) {
        if (cpf.length() != 11 || cpf.chars().distinct().count() == 1) {
            return false;
        }
        return digito(cpf, 9) == cpf.charAt(9) - '0' && digito(cpf, 10) == cpf.charAt(10) - '0';
    }

    private static int digito(String cpf, int tamanho) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += (cpf.charAt(i) - '0') * (tamanho + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    /** 123.456.789-09 */
    public String formatado() {
        return valor.substring(0, 3) + "." + valor.substring(3, 6) + "." + valor.substring(6, 9) + "-" + valor.substring(9);
    }
}
