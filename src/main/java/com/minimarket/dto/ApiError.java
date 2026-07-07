package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ApiError", description = "Estructura estándar para respuestas de error de la API")
public record ApiError(
        @Schema(description = "Código HTTP asociado al error", example = "404")
        int status,
        @Schema(description = "Nombre del error HTTP", example = "Not Found")
        String error,
        @Schema(description = "Detalle comprensible del error", example = "No existe un producto con id 99")
        String message,
        @Schema(description = "Ruta que originó el error", example = "/api/productos/99")
        String path
) {
}
