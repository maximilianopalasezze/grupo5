package com.minimarket.controller;

import com.minimarket.dto.common.MensajeResponse;
import com.minimarket.dto.usuario.*;
import com.minimarket.service.UsuarioService;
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
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Usuarios", description = "Gestión de usuarios, roles y perfil personal")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar usuarios", description = "Solo ADMIN")
    public CollectionModel<EntityModel<UsuarioResponse>> listar() {
        List<EntityModel<UsuarioResponse>> modelos = usuarioService.listar().stream()
                .map(this::modelo).toList();
        return CollectionModel.of(modelos,
                linkTo(methodOn(UsuarioController.class).listar()).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtener usuario", description = "Solo ADMIN")
    public EntityModel<UsuarioResponse> obtener(@PathVariable Long id) {
        return modelo(usuarioService.obtener(id));
    }

    @GetMapping("/me")
    @Operation(summary = "Consultar mi perfil")
    public EntityModel<UsuarioResponse> miPerfil(@Parameter(hidden = true) Authentication authentication) {
        return modelo(usuarioService.obtenerPorUsername(authentication.getName()));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear usuario con roles", description = "Solo ADMIN")
    public ResponseEntity<EntityModel<UsuarioResponse>> crear(@Valid @RequestBody UsuarioCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(modelo(usuarioService.crear(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar usuario y roles", description = "Solo ADMIN")
    public EntityModel<UsuarioResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioUpdateRequest request
    ) {
        return modelo(usuarioService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desactivar usuario", description = "Borrado lógico; solo ADMIN")
    public ResponseEntity<MensajeResponse> desactivar(
            @PathVariable Long id,
            @Parameter(hidden = true) Authentication authentication
    ) {
        usuarioService.desactivar(id, authentication.getName());
        return ResponseEntity.ok(new MensajeResponse("Usuario desactivado correctamente"));
    }

    @PutMapping("/me/password")
    @Operation(summary = "Cambiar mi contraseña")
    public ResponseEntity<MensajeResponse> cambiarPassword(
            @Valid @RequestBody CambioPasswordRequest request,
            @Parameter(hidden = true) Authentication authentication
    ) {
        usuarioService.cambiarPassword(authentication.getName(), request);
        return ResponseEntity.ok(new MensajeResponse("Contraseña actualizada correctamente"));
    }

    private EntityModel<UsuarioResponse> modelo(UsuarioResponse usuario) {
        EntityModel<UsuarioResponse> model = EntityModel.of(usuario,
                linkTo(methodOn(UsuarioController.class).obtener(usuario.id())).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).miPerfil(null)).withRel("mi-perfil")
        );
        if (usuario.roles().contains("CLIENTE")) {
            model.add(linkTo(methodOn(VentaController.class).misVentas(null)).withRel("ventas"));
        }
        return model;
    }
}
