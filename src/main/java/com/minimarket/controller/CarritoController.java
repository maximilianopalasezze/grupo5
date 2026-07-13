package com.minimarket.controller;

import com.minimarket.dto.*;
import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.exception.BadRequestException;
import com.minimarket.exception.ResourceNotFoundException;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.service.CarritoService;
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

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/carrito")
@Tag(name = "Carrito", description = "Operaciones para gestionar productos agregados al carrito con enlaces HATEOAS")
@SecurityRequirement(name = "basicAuth")
public class CarritoController {

    @Autowired
    private CarritoService carritoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @GetMapping
    @Operation(summary = "Listar items del carrito", description = "Obtiene todos los items del carrito e incorpora enlaces de navegacion hacia usuario y producto relacionados.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Items del carrito obtenidos correctamente")
    })
    public CollectionModel<EntityModel<CarritoResponse>> listarCarrito() {
        List<EntityModel<CarritoResponse>> items = carritoService.findAll().stream()
                .map(this::toCarritoModel)
                .toList();
        return CollectionModel.of(items,
                linkTo(methodOn(CarritoController.class).listarCarrito()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener item de carrito por identificador", description = "Consulta un item de carrito especifico mediante su identificador unico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item de carrito encontrado"),
            @ApiResponse(responseCode = "404", description = "Item de carrito no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EntityModel<CarritoResponse> obtenerCarritoPorId(
            @Parameter(description = "Identificador unico del item de carrito", example = "1") @PathVariable Long id) {
        return toCarritoModel(buscarCarrito(id));
    }

    @PostMapping
    @Operation(summary = "Agregar producto al carrito", description = "Registra un producto en el carrito de un usuario y retorna enlaces HATEOAS para continuar la navegacion.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Producto agregado al carrito correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Usuario o producto no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<EntityModel<CarritoResponse>> agregarProductoAlCarrito(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Usuario, producto y cantidad que se desea agregar al carrito",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CarritoRequest.class), examples = @ExampleObject(value = "{\"usuarioId\":1,\"productoId\":1,\"cantidad\":2}")))
            @RequestBody CarritoRequest request) {
        validarCarritoRequest(request);
        Carrito carrito = new Carrito();
        aplicarCarritoRequest(carrito, request);
        Carrito guardado = carritoService.save(carrito);
        return ResponseEntity.status(HttpStatus.CREATED).body(toCarritoModel(guardado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar item de carrito", description = "Actualiza usuario, producto o cantidad de un item existente del carrito.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item de carrito actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Item, usuario o producto no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EntityModel<CarritoResponse> actualizarCarrito(
            @Parameter(description = "Identificador unico del item de carrito", example = "1") @PathVariable Long id,
            @RequestBody CarritoRequest request) {
        validarCarritoRequest(request);
        Carrito carrito = buscarCarrito(id);
        aplicarCarritoRequest(carrito, request);
        Carrito actualizado = carritoService.save(carrito);
        return toCarritoModel(actualizado);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto del carrito", description = "Elimina un item de carrito existente. La respuesta exitosa no incluye cuerpo.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Item de carrito eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Item de carrito no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> eliminarProductoDelCarrito(
            @Parameter(description = "Identificador unico del item de carrito", example = "1") @PathVariable Long id) {
        Carrito carrito = buscarCarrito(id);
        carritoService.deleteById(carrito.getId());
        return ResponseEntity.noContent().build();
    }

    private Carrito buscarCarrito(Long id) {
        Carrito carrito = carritoService.findById(id);
        if (carrito == null) {
            throw new ResourceNotFoundException("No existe un item de carrito con id " + id);
        }
        return carrito;
    }

    private void validarCarritoRequest(CarritoRequest request) {
        if (request.getUsuarioId() == null) {
            throw new BadRequestException("El usuario es obligatorio");
        }
        if (request.getProductoId() == null) {
            throw new BadRequestException("El producto es obligatorio");
        }
        if (request.getCantidad() == null || request.getCantidad() <= 0) {
            throw new BadRequestException("La cantidad debe ser mayor que cero");
        }
    }

    private void aplicarCarritoRequest(Carrito carrito, CarritoRequest request) {
        Usuario usuario = usuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con id " + request.getUsuarioId()));
        Producto producto = productoRepository.findById(request.getProductoId())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un producto con id " + request.getProductoId()));
        carrito.setUsuario(usuario);
        carrito.setProducto(producto);
        carrito.setCantidad(request.getCantidad());
    }

    private EntityModel<CarritoResponse> toCarritoModel(Carrito carrito) {
        CarritoResponse response = toCarritoResponse(carrito);
        return EntityModel.of(response,
                linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(carrito.getId())).withSelfRel(),
                linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("carrito"),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(carrito.getUsuario().getId())).withRel("usuario"),
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(carrito.getProducto().getId())).withRel("producto"));
    }

    private CarritoResponse toCarritoResponse(Carrito carrito) {
        CarritoResponse response = new CarritoResponse();
        response.setId(carrito.getId());
        response.setCantidad(carrito.getCantidad());
        Set<String> roles = carrito.getUsuario().getRoles() == null ? Set.of() : carrito.getUsuario().getRoles().stream()
                .map(rol -> rol.getNombre()).collect(Collectors.toSet());
        response.setUsuario(new UsuarioResumenDto(carrito.getUsuario().getId(), carrito.getUsuario().getUsername(), roles));
        response.setProducto(new ProductoResumenDto(carrito.getProducto().getId(), carrito.getProducto().getNombre(), carrito.getProducto().getPrecio()));
        return response;
    }
}
