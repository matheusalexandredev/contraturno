package br.com.contraturno.erro;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// Atalhos para os erros que a API devolve de propósito.
public final class Erros {

    private Erros() {
    }

    public static ResponseStatusException naoEncontrado(String mensagem) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, mensagem);
    }

    public static ResponseStatusException conflito(String mensagem) {
        return new ResponseStatusException(HttpStatus.CONFLICT, mensagem);
    }

    public static ResponseStatusException invalido(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }
}
