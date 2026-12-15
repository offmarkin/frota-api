package br.ifg.urt.frota_api.exception;

/** Conflito com dado existente, ex.: placa duplicada (HTTP 409) */
public class ConflitoException extends RuntimeException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
