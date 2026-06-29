package com.tituladrive.dto;

public record PdfValidationResult(
        boolean valido,
        boolean advertencia,
        String mensaje,
        int numeroPaginas,
        double nitidez
) {}
