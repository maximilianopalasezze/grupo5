package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representacion publica de un producto")
public class ProductoResponse {
    @Schema(description = "Identificador del producto", example = "1")
    private Long id;

    @Schema(description = "Nombre comercial del producto", example = "Agua mineral 1.5 L")
    private String nombre;

    @Schema(description = "Precio unitario", example = "1290")
    private Double precio;

    @Schema(description = "Stock disponible", example = "35")
    private Integer stock;

    @Schema(description = "Categoria asociada")
    private CategoriaResumenDto categoria;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public CategoriaResumenDto getCategoria() { return categoria; }
    public void setCategoria(CategoriaResumenDto categoria) { this.categoria = categoria; }
}
