package com.minimarket.dto.inventario;

import com.minimarket.entity.enums.TipoMovimiento;

import java.time.LocalDateTime;

public record InventarioResponse(
        Long id,
        Long productoId,
        String productoNombre,
        Integer cantidad,
        TipoMovimiento tipoMovimiento,
        LocalDateTime fechaMovimiento,
        String motivo,
        Integer stockResultante,
        String usuarioResponsable
) {}
