package com.minimarket.controller;

import com.minimarket.dto.*;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.exception.BadRequestException;
import com.minimarket.exception.ResourceNotFoundException;
import com.minimarket.repository.RolRepository;
import com.minimarket.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Administracion de usuarios y roles con enlaces HATEOAS")
@SecurityRequirement(name = "basicAuth")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RolRepository rolRepository;

    @GetMapping
    @Operation(summary = "Listar usuarios", description = "Obtiene todos los usuarios registrados sin exponer contrasenas y agrega enlaces HATEOAS.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuarios obtenidos correctamente")
    })
    public CollectionModel<EntityModel<UsuarioResumenDto>> listarUsuarios() {
        List<EntityModel<UsuarioResumenDto>> usuarios = usuarioService.findAll().stream()
                .map(this::toUsuarioModel)
                .toList();
        return CollectionModel.of(usuarios,
                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por identificador", description = "Consulta un usuario especifico y retorna solo datos publicos.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EntityModel<UsuarioResumenDto> obtenerUsuarioPorId(
            @Parameter(description = "Identificador unico del usuario", example = "1") @PathVariable Long id) {
        return toUsuarioModel(buscarUsuario(id));
    }

    @PostMapping
    @Operation(summary = "Crear usuario", description = "Registra un usuario nuevo con roles asociados. La contrasena se recibe solo en la solicitud y se almacena codificada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Rol no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<EntityModel<UsuarioResumenDto>> guardarUsuario(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Informacion del usuario que se desea registrar",
                    required = true,
                    content = @Content(schema = @Schema(implementation = UsuarioRequest.class), examples = @ExampleObject(value = "{\"username\":\"cliente2\",\"password\":\"Cliente123!\",\"roleIds\":[2]}")))
            @RequestBody UsuarioRequest request) {
        validarUsuarioRequest(request, true);
        Usuario usuario = new Usuario();
        aplicarUsuarioRequest(usuario, request, true);
        Usuario guardado = usuarioService.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(toUsuarioModel(guardado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario", description = "Actualiza los datos publicos, roles o contrasena de un usuario existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Usuario o rol no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EntityModel<UsuarioResumenDto> actualizarUsuario(
            @Parameter(description = "Identificador unico del usuario", example = "1") @PathVariable Long id,
            @RequestBody UsuarioRequest request) {
        validarUsuarioRequest(request, false);
        Usuario usuario = buscarUsuario(id);
        aplicarUsuarioRequest(usuario, request, false);
        Usuario actualizado = usuarioService.save(usuario);
        return toUsuarioModel(actualizado);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar usuario", description = "Elimina un usuario existente. La respuesta exitosa no incluye cuerpo.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuario eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> eliminarUsuario(
            @Parameter(description = "Identificador unico del usuario", example = "1") @PathVariable Long id) {
        Usuario usuario = buscarUsuario(id);
        usuarioService.deleteById(usuario.getId());
        return ResponseEntity.noContent().build();
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con id " + id));
    }

    private void validarUsuarioRequest(UsuarioRequest request, boolean crear) {
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new BadRequestException("El username es obligatorio");
        }
        if (crear && (request.getPassword() == null || request.getPassword().isBlank())) {
            throw new BadRequestException("La contrasena es obligatoria");
        }
    }

    private void aplicarUsuarioRequest(Usuario usuario, UsuarioRequest request, boolean crear) {
        usuario.setUsername(request.getUsername());
        if (crear || (request.getPassword() != null && !request.getPassword().isBlank())) {
            usuario.setPassword(request.getPassword());
        }
        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            Set<Rol> roles = new HashSet<>();
            for (Long rolId : request.getRoleIds()) {
                Rol rol = rolRepository.findById(rolId)
                        .orElseThrow(() -> new ResourceNotFoundException("No existe un rol con id " + rolId));
                roles.add(rol);
            }
            usuario.setRoles(roles);
        }
    }

    private EntityModel<UsuarioResumenDto> toUsuarioModel(Usuario usuario) {
        UsuarioResumenDto response = toUsuarioResponse(usuario);
        return EntityModel.of(response,
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuario.getId())).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("usuarios"),
                linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("carrito"));
    }

    private UsuarioResumenDto toUsuarioResponse(Usuario usuario) {
        Set<String> roles = usuario.getRoles() == null ? Set.of() : usuario.getRoles().stream()
                .map(Rol::getNombre)
                .collect(Collectors.toSet());
        return new UsuarioResumenDto(usuario.getId(), usuario.getUsername(), roles);
    }
}
