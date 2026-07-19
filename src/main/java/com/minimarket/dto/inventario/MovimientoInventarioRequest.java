package com.minimarket.dto.inventario;

import com.minimarket.entity.enums.TipoMovimiento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record MovimientoInventarioRequest(
        @NotNull(message = "El producto es obligatorio") Long productoId,
        @NotNull(message = "El tipo de movimiento es obligatorio") TipoMovimiento tipoMovimiento,
        @NotNull(message = "La cantidad es obligatoria")
        @PositiveOrZero(message = "La cantidad no puede ser negativa") Integer cantidad,
        @NotBlank(message = "El motivo es obligatorio")
        @Size(max = 250, message = "El motivo no puede superar 250 caracteres") String motivo
) {}
