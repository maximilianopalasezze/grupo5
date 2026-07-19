package com.minimarket.repository;

import java.math.BigDecimal;

public interface ProductoVentaProjection {
    Long getProductoId();
    String getProductoNombre();
    Long getUnidadesVendidas();
    BigDecimal getIngresosGenerados();
}
