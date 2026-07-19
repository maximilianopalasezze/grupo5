package com.minimarket.dto.common;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        LocalDateTime timestamp,
        int estado,
        String error,
        String mensaje,
        String ruta,
        Map<String, String> validaciones
) {}
