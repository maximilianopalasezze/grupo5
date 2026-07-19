package com.minimarket.dto.reporte;

import java.math.BigDecimal;

public record ProductoVentaResponse(
        Long productoId,
        String productoNombre,
        Long unidadesVendidas,
        BigDecimal ingresosGenerados
) {}
