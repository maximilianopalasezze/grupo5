package com.minimarket.controller;

import com.minimarket.dto.categoria.CategoriaRequest;
import com.minimarket.dto.categoria.CategoriaResponse;
import com.minimarket.dto.common.MensajeResponse;
import com.minimarket.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
@Tag(name = "Categorías", description = "Catálogo de categorías de productos")
public class CategoriaController {

    private final CategoriaService categoriaService;

    @GetMapping
    @Operation(summary = "Listar categorías")
    public CollectionModel<EntityModel<CategoriaResponse>> listar() {
        List<EntityModel<CategoriaResponse>> modelos = categoriaService.listar().stream()
                .map(this::modelo)
                .toList();
        return CollectionModel.of(modelos,
                linkTo(methodOn(CategoriaController.class).listar()).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listar(null, null, null)).withRel("productos")
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener categoría")
    public EntityModel<CategoriaResponse> obtener(@PathVariable Long id) {
        return modelo(categoriaService.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear categoría", description = "Solo ADMIN")
    public ResponseEntity<EntityModel<CategoriaResponse>> crear(@Valid @RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(modelo(categoriaService.crear(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualizar categoría", description = "Solo ADMIN")
    public EntityModel<CategoriaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaRequest request
    ) {
        return modelo(categoriaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar categoría sin productos", description = "Solo ADMIN")
    public ResponseEntity<MensajeResponse> eliminar(@PathVariable Long id) {
        categoriaService.eliminar(id);
        return ResponseEntity.ok(new MensajeResponse("Categoría eliminada correctamente"));
    }

    private EntityModel<CategoriaResponse> modelo(CategoriaResponse categoria) {
        return EntityModel.of(categoria,
                linkTo(methodOn(CategoriaController.class).obtener(categoria.id())).withSelfRel(),
                linkTo(methodOn(CategoriaController.class).listar()).withRel("categorias"),
                linkTo(methodOn(ProductoController.class).listar(null, categoria.id(), null)).withRel("productos")
        );
    }
}
