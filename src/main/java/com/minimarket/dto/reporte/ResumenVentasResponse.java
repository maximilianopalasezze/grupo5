package com.minimarket.dto.reporte;

import java.math.BigDecimal;

public record ResumenVentasResponse(
        Long ventasCompletadas,
        Long ventasAnuladas,
        BigDecimal ingresosTotales
) {}
