package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(name = "CarritoRequest", description = "Datos requeridos para agregar o modificar un ítem en el carrito")
public record CarritoRequest(
        @NotNull(message = "El usuario es obligatorio")
        @Positive(message = "El identificador de usuario debe ser positivo")
        @Schema(description = "Identificador de un usuario existente", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long usuarioId,

        @NotNull(message = "El producto es obligatorio")
        @Positive(message = "El identificador de producto debe ser positivo")
        @Schema(description = "Identificador de un producto existente", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long productoId,

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor que cero")
        @Schema(description = "Número de unidades solicitadas", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer cantidad
) {
}
