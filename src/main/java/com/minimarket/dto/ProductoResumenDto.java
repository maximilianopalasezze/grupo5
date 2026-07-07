package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ProductoResumen", description = "Datos mínimos del producto asociados a un carrito")
public record ProductoResumenDto(
        @Schema(description = "Identificador del producto", example = "1")
        Long id,
        @Schema(description = "Nombre comercial del producto", example = "Agua mineral 1.5 L")
        String nombre,
        @Schema(description = "Precio unitario del producto", example = "1290.0")
        Double precio
) {
}
