package com.minimarket.dto.venta;

import com.minimarket.entity.enums.TipoEntrega;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CheckoutRequest(
        @NotNull(message = "El tipo de entrega es obligatorio") TipoEntrega tipoEntrega,
        @Size(max = 250, message = "La dirección no puede superar 250 caracteres") String direccionEntrega
) {}
