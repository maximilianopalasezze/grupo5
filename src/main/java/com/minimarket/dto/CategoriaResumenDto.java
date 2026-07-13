package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos resumidos de una categoria")
public class CategoriaResumenDto {
    @Schema(description = "Identificador de la categoria", example = "1")
    private Long id;

    @Schema(description = "Nombre de la categoria", example = "Bebidas")
    private String nombre;

    public CategoriaResumenDto() {}
    public CategoriaResumenDto(Long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
