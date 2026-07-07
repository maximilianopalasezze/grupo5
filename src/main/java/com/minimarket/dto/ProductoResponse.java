package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ProductoResponse", description = "Representación pública de un producto")
public record ProductoResponse(
        @Schema(description = "Identificador generado del producto", example = "1")
        Long id,
        @Schema(description = "Nombre comercial del producto", example = "Agua mineral 1.5 L")
        String nombre,
        @Schema(description = "Precio de venta en pesos chilenos", example = "1290.0")
        Double precio,
        @Schema(description = "Unidades disponibles", example = "35")
        Integer stock,
        @Schema(description = "Categoría asociada, expuesta sin relaciones internas")
        CategoriaResumenDto categoria
) {
}
