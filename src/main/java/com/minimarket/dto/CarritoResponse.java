package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representacion publica de un item de carrito")
public class CarritoResponse {
    @Schema(description = "Identificador del item de carrito", example = "1")
    private Long id;

    @Schema(description = "Usuario propietario del carrito")
    private UsuarioResumenDto usuario;

    @Schema(description = "Producto agregado al carrito")
    private ProductoResumenDto producto;

    @Schema(description = "Cantidad solicitada", example = "2")
    private Integer cantidad;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public UsuarioResumenDto getUsuario() { return usuario; }
    public void setUsuario(UsuarioResumenDto usuario) { this.usuario = usuario; }
    public ProductoResumenDto getProducto() { return producto; }
    public void setProducto(ProductoResumenDto producto) { this.producto = producto; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}
