package com.minimarket.dto.venta;

import com.minimarket.entity.enums.EstadoVenta;
import com.minimarket.entity.enums.TipoEntrega;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VentaResponse(
        Long id,
        Long usuarioId,
        String usuario,
        LocalDateTime fecha,
        BigDecimal total,
        EstadoVenta estado,
        TipoEntrega tipoEntrega,
        String direccionEntrega,
        List<DetalleVentaResponse> detalles
) {}
