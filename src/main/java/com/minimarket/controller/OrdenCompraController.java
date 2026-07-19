package com.minimarket.controller;

import com.minimarket.dto.ordencompra.ActualizarEstadoOrdenRequest;
import com.minimarket.dto.ordencompra.OrdenCompraResponse;
import com.minimarket.service.OrdenCompraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/ordenes-compra")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Órdenes de compra", description = "Reposición automática cuando el stock alcanza su mínimo")
public class OrdenCompraController {

    private final OrdenCompraService ordenCompraService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','CAJERO')")
    @Operation(summary = "Listar órdenes de compra")
    public CollectionModel<EntityModel<OrdenCompraResponse>> listar() {
        List<EntityModel<OrdenCompraResponse>> modelos = ordenCompraService.listar().stream()
                .map(this::modelo)
                .toList();
        return CollectionModel.of(modelos,
                linkTo(methodOn(OrdenCompraController.class).listar()).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CAJERO')")
    @Operation(summary = "Obtener orden de compra")
    public EntityModel<OrdenCompraResponse> obtener(@PathVariable Long id) {
        return modelo(ordenCompraService.obtener(id));
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar estado de la orden", description = "Solo ADMIN")
    public EntityModel<OrdenCompraResponse> actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEstadoOrdenRequest request
    ) {
        return modelo(ordenCompraService.actualizarEstado(id, request.estado()));
    }

    private EntityModel<OrdenCompraResponse> modelo(OrdenCompraResponse orden) {
        return EntityModel.of(orden,
                linkTo(methodOn(OrdenCompraController.class).obtener(orden.id())).withSelfRel(),
                linkTo(methodOn(OrdenCompraController.class).listar()).withRel("ordenes-compra"),
                linkTo(methodOn(ProductoController.class).obtener(orden.productoId())).withRel("producto")
        );
    }
}
