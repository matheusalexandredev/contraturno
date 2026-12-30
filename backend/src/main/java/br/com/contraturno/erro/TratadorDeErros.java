package br.com.contraturno.erro;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

// Todos os erros saem no mesmo formato JSON (ProblemDetail), com a mensagem em "detail".
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    // Dados inválidos: além da mensagem, informa o problema de cada campo.
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException erro, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> campos = new LinkedHashMap<>();
        erro.getBindingResult().getFieldErrors()
                .forEach(campo -> campos.putIfAbsent(campo.getField(), campo.getDefaultMessage()));

        ProblemDetail corpo = ProblemDetail.forStatusAndDetail(status, "Confira os dados enviados.");
        corpo.setProperty("campos", campos);
        return handleExceptionInternal(erro, corpo, headers, status, request);
    }

    // Última defesa: uma regra do banco (UNIQUE, por exemplo) recusou a gravação.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail dadosEmConflito(DataIntegrityViolationException erro) {
        logger.warn("Gravação recusada pelo banco", erro);
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Os dados entram em conflito com um cadastro existente.");
    }
}
