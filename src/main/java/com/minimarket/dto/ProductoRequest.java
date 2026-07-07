package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

@Schema(name = "ProductoRequest", description = "Datos requeridos para crear o actualizar un producto")
public record ProductoRequest(
        @NotBlank(message = "El nombre del producto es obligatorio")
        @Schema(description = "Nombre comercial del producto", example = "Agua mineral 1.5 L", requiredMode = Schema.RequiredMode.REQUIRED)
        String nombre,

        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor que cero")
        @Schema(description = "Precio de venta en pesos chilenos", example = "1290.0", requiredMode = Schema.RequiredMode.REQUIRED)
        Double precio,

        @NotNull(message = "El stock es obligatorio")
        @PositiveOrZero(message = "El stock no puede ser negativo")
        @Schema(description = "Unidades disponibles en inventario", example = "35", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer stock,

        @NotNull(message = "La categoría es obligatoria")
        @Positive(message = "El identificador de categoría debe ser positivo")
        @Schema(description = "Identificador de una categoría existente", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long categoriaId
) {
}
