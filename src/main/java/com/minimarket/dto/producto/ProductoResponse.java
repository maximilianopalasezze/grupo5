package com.minimarket.dto.producto;

import com.minimarket.dto.categoria.CategoriaResponse;

import java.math.BigDecimal;

public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        BigDecimal porcentajeDescuento,
        BigDecimal precioFinal,
        Integer stock,
        Integer stockMinimo,
        Boolean disponible,
        Boolean bajoStock,
        Boolean activo,
        CategoriaResponse categoria
) {}
