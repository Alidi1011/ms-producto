package com.reto.pacifico.ms_producto.exception;

import java.time.LocalDateTime;

public record ErrorResponse (
    int status,
    String code,
    String message,
    LocalDateTime dateTime
){}
