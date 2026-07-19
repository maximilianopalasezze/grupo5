package com.minimarket.dto.ordencompra;

import com.minimarket.entity.enums.EstadoOrdenCompra;

import java.time.LocalDateTime;

public record OrdenCompraResponse(
        Long id,
        Long productoId,
        String productoNombre,
        Integer stockActual,
        Integer stockMinimo,
        Integer cantidadSugerida,
        LocalDateTime fechaGeneracion,
        EstadoOrdenCompra estado,
        String motivo
) {}
