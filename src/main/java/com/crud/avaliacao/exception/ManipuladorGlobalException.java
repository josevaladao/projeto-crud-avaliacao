package com.crud.avaliacao.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ManipuladorGlobalException {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {

        Map<String, Object> erro = new HashMap<>();

        erro.put("dataHora", LocalDateTime.now());
        erro.put("mensagem", ex.getMessage());
        erro.put("status", HttpStatus.NOT_FOUND.value());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<Map<String, Object>> tratarRegraNegocio(RegraNegocioException ex) {

        Map<String, Object> erro = new HashMap<>();

        erro.put("dataHora", LocalDateTime.now());
        erro.put("mensagem", ex.getMessage());
        erro.put("status", HttpStatus.BAD_REQUEST.value());

        return ResponseEntity.badRequest().body(erro);
    }
}
