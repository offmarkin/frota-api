package br.ifg.urt.frota_api.exception;

/** Recurso não encontrado (HTTP 404) */
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
