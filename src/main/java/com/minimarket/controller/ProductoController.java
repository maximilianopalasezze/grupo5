package com.minimarket.controller;

import com.minimarket.dto.common.MensajeResponse;
import com.minimarket.dto.producto.ProductoRequest;
import com.minimarket.dto.producto.ProductoResponse;
import com.minimarket.dto.producto.ProductoUpdateRequest;
import com.minimarket.service.ProductoService;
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
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Productos, precios, promociones y disponibilidad")
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    @Operation(summary = "Listar y filtrar productos")
    public CollectionModel<EntityModel<ProductoResponse>> listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Boolean soloDisponibles
    ) {
        List<EntityModel<ProductoResponse>> modelos = productoService
                .listar(nombre, categoriaId, soloDisponibles)
                .stream().map(this::modelo).toList();
        return CollectionModel.of(modelos,
                linkTo(methodOn(ProductoController.class).listar(nombre, categoriaId, soloDisponibles)).withSelfRel(),
                linkTo(methodOn(CategoriaController.class).listar()).withRel("categorias")
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto")
    public EntityModel<ProductoResponse> obtener(@PathVariable Long id) {
        return modelo(productoService.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear producto", description = "Solo ADMIN. Registra el stock inicial en inventario")
    public ResponseEntity<EntityModel<ProductoResponse>> crear(
            @Valid @RequestBody ProductoRequest request,
            @Parameter(hidden = true) Authentication authentication
    ) {
        ProductoResponse response = productoService.crear(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(modelo(response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualizar producto", description = "Solo ADMIN. El stock se cambia mediante inventario")
    public EntityModel<ProductoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoUpdateRequest request
    ) {
        return modelo(productoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Desactivar producto", description = "Borrado lógico para mantener historial")
    public ResponseEntity<MensajeResponse> desactivar(@PathVariable Long id) {
        productoService.desactivar(id);
        return ResponseEntity.ok(new MensajeResponse("Producto desactivado correctamente"));
    }

    private EntityModel<ProductoResponse> modelo(ProductoResponse producto) {
        return EntityModel.of(producto,
                linkTo(methodOn(ProductoController.class).obtener(producto.id())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listar(null, null, null)).withRel("productos"),
                linkTo(methodOn(CategoriaController.class).obtener(producto.categoria().id())).withRel("categoria")
        );
    }
}
