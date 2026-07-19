package com.minimarket.controller;

import com.minimarket.dto.auth.AuthResponse;
import com.minimarket.dto.auth.LoginRequest;
import com.minimarket.dto.auth.RegistroRequest;
import com.minimarket.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Registro e inicio de sesión mediante JWT")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registro")
    @Operation(summary = "Registrar cliente", description = "Crea una cuenta con rol CLIENTE y entrega un token JWT")
    public ResponseEntity<EntityModel<AuthResponse>> registrar(@Valid @RequestBody RegistroRequest request) {
        AuthResponse response = authService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(modelo(response));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Valida credenciales BCrypt y retorna un token Bearer JWT")
    public ResponseEntity<EntityModel<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(modelo(authService.login(request)));
    }

    private EntityModel<AuthResponse> modelo(AuthResponse response) {
        return EntityModel.of(response,
                linkTo(methodOn(UsuarioController.class).miPerfil(null)).withRel("mi-perfil"),
                linkTo(methodOn(ProductoController.class).listar(null, null, true)).withRel("productos-disponibles")
        );
    }
}
