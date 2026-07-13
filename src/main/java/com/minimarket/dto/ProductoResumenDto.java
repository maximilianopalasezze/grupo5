package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos resumidos de un producto")
public class ProductoResumenDto {
    @Schema(description = "Identificador del producto", example = "1")
    private Long id;

    @Schema(description = "Nombre comercial del producto", example = "Agua mineral 1.5 L")
    private String nombre;

    @Schema(description = "Precio unitario del producto", example = "1290")
    private Double precio;

    public ProductoResumenDto() {}
    public ProductoResumenDto(Long id, String nombre, Double precio) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }
}
