package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "CarritoResponse", description = "Representación pública de un ítem del carrito")
public record CarritoResponse(
        @Schema(description = "Identificador generado del ítem de carrito", example = "1")
        Long id,
        @Schema(description = "Usuario propietario, sin contraseña ni roles internos")
        UsuarioResumenDto usuario,
        @Schema(description = "Producto agregado al carrito")
        ProductoResumenDto producto,
        @Schema(description = "Número de unidades solicitadas", example = "2")
        Integer cantidad
) {
}
