package com.minimarket.dto.ordencompra;

import com.minimarket.entity.enums.EstadoOrdenCompra;
import jakarta.validation.constraints.NotNull;

public record ActualizarEstadoOrdenRequest(
        @NotNull(message = "El estado es obligatorio") EstadoOrdenCompra estado
) {}
