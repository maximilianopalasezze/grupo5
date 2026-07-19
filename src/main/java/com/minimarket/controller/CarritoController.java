package com.minimarket.controller;

import com.minimarket.dto.carrito.*;
import com.minimarket.dto.common.MensajeResponse;
import com.minimarket.service.CarritoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/carrito")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CLIENTE')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Carrito", description = "Carrito personal del cliente autenticado")
public class CarritoController {

    private final CarritoService carritoService;

    @GetMapping
    @Operation(summary = "Consultar mi carrito")
    public EntityModel<CarritoResponse> obtener(@Parameter(hidden = true) Authentication authentication) {
        return modelo(carritoService.obtener(authentication.getName()));
    }

    @PostMapping("/items")
    @Operation(summary = "Agregar producto al carrito")
    public EntityModel<CarritoResponse> agregar(
            @Valid @RequestBody CarritoItemRequest request,
            @Parameter(hidden = true) Authentication authentication
    ) {
        return modelo(carritoService.agregar(authentication.getName(), request));
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "Actualizar cantidad de un ítem")
    public EntityModel<CarritoResponse> actualizar(
            @PathVariable Long itemId,
            @Valid @RequestBody ActualizarCantidadRequest request,
            @Parameter(hidden = true) Authentication authentication
    ) {
        return modelo(carritoService.actualizar(authentication.getName(), itemId, request));
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Eliminar ítem del carrito")
    public EntityModel<CarritoResponse> eliminar(
            @PathVariable Long itemId,
            @Parameter(hidden = true) Authentication authentication
    ) {
        return modelo(carritoService.eliminar(authentication.getName(), itemId));
    }

    @DeleteMapping
    @Operation(summary = "Vaciar carrito")
    public ResponseEntity<MensajeResponse> vaciar(@Parameter(hidden = true) Authentication authentication) {
        carritoService.vaciar(authentication.getName());
        return ResponseEntity.ok(new MensajeResponse("Carrito vaciado correctamente"));
    }

    private EntityModel<CarritoResponse> modelo(CarritoResponse response) {
        return EntityModel.of(response,
                linkTo(methodOn(CarritoController.class).obtener(null)).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listar(null, null, true)).withRel("productos-disponibles"),
                linkTo(methodOn(VentaController.class).checkout(null, null)).withRel("finalizar-compra")
        );
    }
}
