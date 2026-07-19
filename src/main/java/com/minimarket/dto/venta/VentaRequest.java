package com.minimarket.dto.venta;

import com.minimarket.entity.enums.TipoEntrega;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record VentaRequest(
        Long usuarioId,
        @NotNull(message = "El tipo de entrega es obligatorio") TipoEntrega tipoEntrega,
        @Size(max = 250, message = "La dirección no puede superar 250 caracteres") String direccionEntrega,
        @NotEmpty(message = "La venta debe incluir al menos un producto") List<@Valid VentaItemRequest> items
) {}
