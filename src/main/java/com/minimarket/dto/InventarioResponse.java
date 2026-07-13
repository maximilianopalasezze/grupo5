package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;

@Schema(description = "Representacion publica de un movimiento de inventario")
public class InventarioResponse {
    @Schema(description = "Identificador del movimiento", example = "1")
    private Long id;
    @Schema(description = "Producto asociado al movimiento")
    private ProductoResumenDto producto;
    @Schema(description = "Cantidad registrada", example = "10")
    private Integer cantidad;
    @Schema(description = "Tipo de movimiento", example = "ENTRADA")
    private String tipoMovimiento;
    @Schema(description = "Fecha del movimiento")
    private Date fechaMovimiento;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ProductoResumenDto getProducto() { return producto; }
    public void setProducto(ProductoResumenDto producto) { this.producto = producto; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public String getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(String tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }
    public Date getFechaMovimiento() { return fechaMovimiento; }
    public void setFechaMovimiento(Date fechaMovimiento) { this.fechaMovimiento = fechaMovimiento; }
}
