package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "CategoriaResumen", description = "Información mínima de una categoría asociada a un producto")
public record CategoriaResumenDto(
        @Schema(description = "Identificador de la categoría", example = "1")
        Long id,
        @Schema(description = "Nombre de la categoría", example = "Bebidas")
        String nombre
) {
}
