package com.minimarket.controller;

import com.minimarket.dto.ApiError;
import com.minimarket.dto.CarritoRequest;
import com.minimarket.dto.CarritoResponse;
import com.minimarket.dto.ProductoResumenDto;
import com.minimarket.dto.UsuarioResumenDto;
import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.service.CarritoService;
import com.minimarket.service.ProductoService;
import com.minimarket.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/carrito")
@Tag(name = "Carrito", description = "Operaciones CRUD para administrar productos agregados al carrito de compra")
@SecurityRequirement(name = "basicAuth")
public class CarritoController {

    private final CarritoService carritoService;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;

    public CarritoController(CarritoService carritoService, UsuarioService usuarioService, ProductoService productoService) {
        this.carritoService = carritoService;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
    }

    @Operation(
            summary = "Listar ítems de carrito",
            description = "Obtiene todos los productos que han sido agregados a los carritos registrados."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ítems de carrito obtenidos correctamente",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = CarritoResponse.class)))),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping
    public List<CarritoResponse> listarCarrito() {
        return carritoService.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Operation(
            summary = "Obtener ítem de carrito por identificador",
            description = "Consulta un ítem de carrito específico mediante su identificador único."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ítem de carrito encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoResponse.class))),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Ítem de carrito no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
                            examples = @ExampleObject(value = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"No existe un ítem de carrito con id 99\",\"path\":\"/api/carrito/99\"}")))
    })
    @GetMapping("/{id}")
    public CarritoResponse obtenerCarritoPorId(
            @Parameter(description = "Identificador único del ítem de carrito", required = true, example = "1")
            @PathVariable Long id) {
        return toResponse(obtenerCarrito(id));
    }

    @Operation(
            summary = "Agregar producto al carrito",
            description = "Registra un ítem de carrito utilizando identificadores existentes de usuario y producto."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto agregado al carrito correctamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Usuario o producto no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping
    public ResponseEntity<CarritoResponse> agregarProductoAlCarrito(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Usuario, producto y cantidad que se desea agregar al carrito",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoRequest.class),
                            examples = @ExampleObject(value = "{\"usuarioId\":1,\"productoId\":1,\"cantidad\":2}"))
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody CarritoRequest request) {

        Carrito carrito = new Carrito();
        aplicarDatos(request, carrito);
        Carrito guardado = carritoService.save(carrito);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(guardado));
    }

    @Operation(
            summary = "Actualizar ítem de carrito",
            description = "Modifica el usuario, producto o cantidad de un ítem de carrito existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ítem de carrito actualizado correctamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Ítem, usuario o producto no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @PutMapping("/{id}")
    public CarritoResponse actualizarCarrito(
            @Parameter(description = "Identificador único del ítem de carrito", required = true, example = "1")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Datos actualizados del ítem de carrito",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoRequest.class),
                            examples = @ExampleObject(value = "{\"usuarioId\":1,\"productoId\":1,\"cantidad\":3}"))
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody CarritoRequest request) {

        Carrito carrito = obtenerCarrito(id);
        aplicarDatos(request, carrito);
        return toResponse(carritoService.save(carrito));
    }

    @Operation(
            summary = "Eliminar producto del carrito",
            description = "Elimina un ítem de carrito existente. La respuesta exitosa no incluye cuerpo."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Ítem de carrito eliminado correctamente"),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Ítem de carrito no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProductoDelCarrito(
            @Parameter(description = "Identificador único del ítem de carrito", required = true, example = "1")
            @PathVariable Long id) {
        carritoService.deleteById(obtenerCarrito(id).getId());
        return ResponseEntity.noContent().build();
    }

    private Carrito obtenerCarrito(Long id) {
        Carrito carrito = carritoService.findById(id);
        if (carrito == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe un ítem de carrito con id " + id);
        }
        return carrito;
    }

    private void aplicarDatos(CarritoRequest request, Carrito carrito) {
        Usuario usuario = usuarioService.findById(request.usuarioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe un usuario con id " + request.usuarioId()));

        Producto producto = productoService.findById(request.productoId());
        if (producto == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe un producto con id " + request.productoId());
        }

        carrito.setUsuario(usuario);
        carrito.setProducto(producto);
        carrito.setCantidad(request.cantidad());
    }

    private CarritoResponse toResponse(Carrito carrito) {
        Usuario usuario = carrito.getUsuario();
        Producto producto = carrito.getProducto();

        return new CarritoResponse(
                carrito.getId(),
                new UsuarioResumenDto(usuario.getId(), usuario.getUsername()),
                new ProductoResumenDto(producto.getId(), producto.getNombre(), producto.getPrecio()),
                carrito.getCantidad()
        );
    }
}
