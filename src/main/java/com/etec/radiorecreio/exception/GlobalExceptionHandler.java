package com.etec.radiorecreio.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ApiError> tratarNaoEncontrado(
            RecursoNaoEncontradoException ex, HttpServletRequest request
    ) {
        return resposta(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ApiError> tratarRegraDeNegocio(
            RegraNegocioException ex, HttpServletRequest request
    ) {
        return resposta(HttpStatus.CONFLICT, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(SolicitacaoInvalidaException.class)
    public ResponseEntity<ApiError> tratarSolicitacaoInvalida(
            SolicitacaoInvalidaException ex, HttpServletRequest request
    ) {
        return resposta(HttpStatus.BAD_REQUEST, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> tratarValidacao(
            MethodArgumentNotValidException ex, HttpServletRequest request
    ) {
        Map<String, String> detalhes = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(erro ->
                detalhes.putIfAbsent(erro.getField(), erro.getDefaultMessage())
        );
        return resposta(HttpStatus.BAD_REQUEST, "Existem campos inválidos na requisição.", request, detalhes);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiError> tratarValidacaoDeParametros(
            HandlerMethodValidationException ex, HttpServletRequest request
    ) {
        return resposta(HttpStatus.BAD_REQUEST, "Um ou mais parâmetros da rota são inválidos.", request, Map.of());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> tratarViolacaoDeRestricao(
            ConstraintViolationException ex, HttpServletRequest request
    ) {
        Map<String, String> detalhes = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(violacao ->
                detalhes.put(violacao.getPropertyPath().toString(), violacao.getMessage())
        );
        return resposta(HttpStatus.BAD_REQUEST, "Parâmetro inválido.", request, detalhes);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> tratarJsonInvalido(
            HttpMessageNotReadableException ex, HttpServletRequest request
    ) {
        return resposta(HttpStatus.BAD_REQUEST, "O corpo da requisição está ausente ou contém JSON inválido.", request, Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> tratarIntegridadeDoBanco(
            DataIntegrityViolationException ex, HttpServletRequest request
    ) {
        return resposta(HttpStatus.CONFLICT, "A operação viola uma restrição do banco de dados.", request, Map.of());
    }

    private ResponseEntity<ApiError> resposta(
            HttpStatus status,
            String mensagem,
            HttpServletRequest request,
            Map<String, String> detalhes
    ) {
        ApiError corpo = new ApiError(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                request.getRequestURI(),
                detalhes
        );
        return ResponseEntity.status(status).body(corpo);
    }
}
