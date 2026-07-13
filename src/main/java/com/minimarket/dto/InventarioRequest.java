package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;

@Schema(description = "Datos para registrar o actualizar un movimiento de inventario")
public class InventarioRequest {
    @Schema(description = "Identificador del producto asociado al movimiento", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productoId;

    @Schema(description = "Cantidad del movimiento", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer cantidad;

    @Schema(description = "Tipo de movimiento", example = "ENTRADA", requiredMode = Schema.RequiredMode.REQUIRED)
    private String tipoMovimiento;

    @Schema(description = "Fecha del movimiento. Si se omite, se usa la fecha actual")
    private Date fechaMovimiento;

    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public String getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(String tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }
    public Date getFechaMovimiento() { return fechaMovimiento; }
    public void setFechaMovimiento(Date fechaMovimiento) { this.fechaMovimiento = fechaMovimiento; }
}
