package com.minimarket.dto.carrito;

import java.math.BigDecimal;
import java.util.List;

public record CarritoResponse(
        String usuario,
        List<CarritoItemResponse> items,
        BigDecimal total
) {}
