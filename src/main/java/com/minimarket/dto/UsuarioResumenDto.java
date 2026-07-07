package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "UsuarioResumen", description = "Datos públicos mínimos del usuario propietario del carrito")
public record UsuarioResumenDto(
        @Schema(description = "Identificador del usuario", example = "1")
        Long id,
        @Schema(description = "Nombre de usuario", example = "swaggeradmin")
        String username
) {
}
