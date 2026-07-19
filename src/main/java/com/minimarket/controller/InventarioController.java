package com.minimarket.controller;

import com.minimarket.dto.inventario.InventarioResponse;
import com.minimarket.dto.inventario.MovimientoInventarioRequest;
import com.minimarket.service.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/inventario")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Inventario", description = "Trazabilidad de entradas, salidas y ajustes de stock")
public class InventarioController {

    private final InventarioService inventarioService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','CAJERO')")
    @Operation(summary = "Listar movimientos de inventario")
    public CollectionModel<EntityModel<InventarioResponse>> listar(
            @RequestParam(required = false) Long productoId
    ) {
        List<EntityModel<InventarioResponse>> modelos = inventarioService.listar(productoId).stream()
                .map(this::modelo).toList();
        return CollectionModel.of(modelos,
                linkTo(methodOn(InventarioController.class).listar(productoId)).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listar(null, null, null)).withRel("productos")
        );
    }

    @PostMapping("/movimientos")
    @PreAuthorize("hasAnyRole('ADMIN','CAJERO')")
    @Operation(summary = "Registrar entrada, salida o ajuste")
    public ResponseEntity<EntityModel<InventarioResponse>> registrar(
            @Valid @RequestBody MovimientoInventarioRequest request,
            @Parameter(hidden = true) Authentication authentication
    ) {
        InventarioResponse response = inventarioService.registrar(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(modelo(response));
    }

    private EntityModel<InventarioResponse> modelo(InventarioResponse movimiento) {
        return EntityModel.of(movimiento,
                linkTo(methodOn(InventarioController.class).listar(movimiento.productoId())).withRel("historial-producto"),
                linkTo(methodOn(ProductoController.class).obtener(movimiento.productoId())).withRel("producto")
        );
    }
}
