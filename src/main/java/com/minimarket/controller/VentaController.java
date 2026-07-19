package com.minimarket.controller;

import com.minimarket.dto.venta.CheckoutRequest;
import com.minimarket.dto.venta.VentaRequest;
import com.minimarket.dto.venta.VentaResponse;
import com.minimarket.service.VentaService;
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
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Ventas", description = "Ventas transaccionales con validación y descuento automático de stock")
public class VentaController {

    private final VentaService ventaService;

    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENTE','CAJERO','ADMIN')")
    @Operation(summary = "Crear venta", description = "CLIENTE compra para sí; CAJERO/ADMIN puede indicar usuarioId")
    public ResponseEntity<EntityModel<VentaResponse>> crear(
            @Valid @RequestBody VentaRequest request,
            @Parameter(hidden = true) Authentication authentication
    ) {
        VentaResponse response = ventaService.crear(request, authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(modelo(response));
    }

    @PostMapping("/checkout")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Finalizar compra del carrito")
    public ResponseEntity<EntityModel<VentaResponse>> checkout(
            @Valid @RequestBody CheckoutRequest request,
            @Parameter(hidden = true) Authentication authentication
    ) {
        VentaResponse response = ventaService.checkoutCarrito(request, authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(modelo(response));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','CAJERO')")
    @Operation(summary = "Listar todas las ventas", description = "ADMIN o CAJERO")
    public CollectionModel<EntityModel<VentaResponse>> listar() {
        List<EntityModel<VentaResponse>> modelos = ventaService.listarTodas().stream()
                .map(this::modelo).toList();
        return CollectionModel.of(modelos,
                linkTo(methodOn(VentaController.class).listar()).withSelfRel(),
                linkTo(methodOn(ReporteController.class).resumenVentas()).withRel("resumen")
        );
    }

    @GetMapping("/mias")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar mis ventas")
    public CollectionModel<EntityModel<VentaResponse>> misVentas(
            @Parameter(hidden = true) Authentication authentication
    ) {
        List<EntityModel<VentaResponse>> modelos = ventaService.listarMias(authentication.getName()).stream()
                .map(this::modelo).toList();
        return CollectionModel.of(modelos,
                linkTo(methodOn(VentaController.class).misVentas(null)).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtener venta", description = "El cliente solo puede consultar ventas propias")
    public EntityModel<VentaResponse> obtener(
            @PathVariable Long id,
            @Parameter(hidden = true) Authentication authentication
    ) {
        return modelo(ventaService.obtener(id, authentication));
    }

    @PutMapping("/{id}/anular")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Anular venta", description = "Solo ADMIN; repone stock automáticamente")
    public EntityModel<VentaResponse> anular(
            @PathVariable Long id,
            @Parameter(hidden = true) Authentication authentication
    ) {
        return modelo(ventaService.anular(id, authentication.getName()));
    }

    private EntityModel<VentaResponse> modelo(VentaResponse venta) {
        return EntityModel.of(venta,
                linkTo(methodOn(VentaController.class).obtener(venta.id(), null)).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listar(null, null, true)).withRel("productos")
        );
    }
}
