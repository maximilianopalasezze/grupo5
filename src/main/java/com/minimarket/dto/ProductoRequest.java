package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos requeridos para crear o actualizar un producto")
public class ProductoRequest {
    @Schema(description = "Nombre comercial del producto", example = "Agua mineral 1.5 L", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @Schema(description = "Precio unitario del producto", example = "1290", requiredMode = Schema.RequiredMode.REQUIRED)
    private Double precio;

    @Schema(description = "Unidades disponibles en inventario", example = "35", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer stock;

    @Schema(description = "Identificador de la categoria asociada", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long categoriaId;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
}
