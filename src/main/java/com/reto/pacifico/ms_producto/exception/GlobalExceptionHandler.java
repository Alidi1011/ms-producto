package com.reto.pacifico.ms_producto.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(WebExchangeBindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Mono<ErrorResponse> handleValidation(WebExchangeBindException ex) {
        String message = ex.getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        if (message.isEmpty()) {
            message = "Solicitud inválida";
        }
        return Mono.just(new ErrorResponse(400, "VALIDATION", message, LocalDateTime.now()));
    }

    /*@ExceptionHandler(RuntimeException.class)
    public Mono<ResponseEntity<Map<String,String>>> handle(RuntimeException ex) {
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage())));
    }*/

    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Mono<ErrorResponse> handleNotFound(ProductNotFoundException ex) {
        return Mono.just(new ErrorResponse(404,
                "PRODUCT_NOT_FOUND",
                ex.getMessage(),
                LocalDateTime.now()));
    }

    /*@ExceptionHandler(IllegalArgumentException.class)
    public Mono<ResponseEntity<Map<String,String>>> handleBad(IllegalArgumentException ex) {
        return Mono.just(ResponseEntity.badRequest().body(Map.of("error", ex.getMessage())));
    }*/

    @ExceptionHandler(DataInvalidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Mono<ErrorResponse> handleInvalidData(DataInvalidException ex) {
        return Mono.just(new ErrorResponse(400,
                "INVALID_DATA",
                ex.getMessage(),
                LocalDateTime.now()));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Mono<ErrorResponse> handleGeneral(Exception ex) {
        return Mono.just(new ErrorResponse(500,
                "INTERN_ERROR",
                "General Error",
                LocalDateTime.now()));
    }
}
