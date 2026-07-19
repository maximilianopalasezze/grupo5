package com.minimarket.dto.carrito;

import java.math.BigDecimal;

public record CarritoItemResponse(
        Long id,
        Long productoId,
        String productoNombre,
        BigDecimal precioUnitario,
        Integer cantidad,
        BigDecimal subtotal,
        Integer stockDisponible
) {}
