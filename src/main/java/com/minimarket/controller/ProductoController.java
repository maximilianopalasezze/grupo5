package com.minimarket.controller;

import com.minimarket.dto.*;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.exception.BadRequestException;
import com.minimarket.exception.ResourceNotFoundException;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.service.ProductoService;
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

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Gestion del catalogo de productos del minimarket con enlaces HATEOAS")
@SecurityRequirement(name = "basicAuth")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @GetMapping
    @Operation(summary = "Listar productos", description = "Obtiene todos los productos registrados y agrega enlaces HATEOAS para navegar al detalle de cada recurso.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Productos obtenidos correctamente")
    })
    public CollectionModel<EntityModel<ProductoResponse>> listarProductos() {
        List<EntityModel<ProductoResponse>> productos = productoService.findAll().stream()
                .map(this::toProductoModel)
                .toList();
        return CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por identificador", description = "Consulta un producto especifico mediante su identificador unico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EntityModel<ProductoResponse> obtenerProductoPorId(
            @Parameter(description = "Identificador unico del producto", example = "1") @PathVariable Long id) {
        Producto producto = buscarProducto(id);
        return toProductoModel(producto);
    }

    @PostMapping
    @Operation(summary = "Crear producto", description = "Registra un producto nuevo y retorna su representacion con enlaces HATEOAS.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Producto creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<EntityModel<ProductoResponse>> guardarProducto(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Informacion del producto que se desea registrar",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ProductoRequest.class), examples = @ExampleObject(value = "{\"nombre\":\"Agua mineral 1.5 L\",\"precio\":1290,\"stock\":35,\"categoriaId\":1}")))
            @RequestBody ProductoRequest request) {
        validarProductoRequest(request);
        Producto producto = new Producto();
        aplicarProductoRequest(producto, request);
        Producto guardado = productoService.save(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(toProductoModel(guardado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto", description = "Modifica los datos de un producto existente y conserva enlaces HATEOAS para navegacion.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Producto o categoria no encontrada", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EntityModel<ProductoResponse> actualizarProducto(
            @Parameter(description = "Identificador unico del producto", example = "1") @PathVariable Long id,
            @RequestBody ProductoRequest request) {
        validarProductoRequest(request);
        Producto producto = buscarProducto(id);
        aplicarProductoRequest(producto, request);
        Producto actualizado = productoService.save(producto);
        return toProductoModel(actualizado);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto", description = "Elimina un producto existente. La respuesta exitosa no incluye cuerpo.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Producto eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> eliminarProducto(
            @Parameter(description = "Identificador unico del producto", example = "1") @PathVariable Long id) {
        Producto producto = buscarProducto(id);
        productoService.deleteById(producto.getId());
        return ResponseEntity.noContent().build();
    }

    private Producto buscarProducto(Long id) {
        Producto producto = productoService.findById(id);
        if (producto == null) {
            throw new ResourceNotFoundException("No existe un producto con id " + id);
        }
        return producto;
    }

    private void validarProductoRequest(ProductoRequest request) {
        if (request.getNombre() == null || request.getNombre().isBlank()) {
            throw new BadRequestException("El nombre del producto es obligatorio");
        }
        if (request.getPrecio() == null || request.getPrecio() <= 0) {
            throw new BadRequestException("El precio debe ser mayor que cero");
        }
        if (request.getStock() == null || request.getStock() < 0) {
            throw new BadRequestException("El stock no puede ser negativo");
        }
        if (request.getCategoriaId() == null) {
            throw new BadRequestException("La categoria es obligatoria");
        }
    }

    private void aplicarProductoRequest(Producto producto, ProductoRequest request) {
        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("No existe una categoria con id " + request.getCategoriaId()));
        producto.setNombre(request.getNombre());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        producto.setCategoria(categoria);
    }

    private EntityModel<ProductoResponse> toProductoModel(Producto producto) {
        ProductoResponse response = toProductoResponse(producto);
        return EntityModel.of(response,
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"),
                linkTo(methodOn(CategoriaController.class).obtenerCategoriaPorId(producto.getCategoria().getId())).withRel("categoria"),
                linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario()).withRel("inventario"));
    }

    private ProductoResponse toProductoResponse(Producto producto) {
        ProductoResponse response = new ProductoResponse();
        response.setId(producto.getId());
        response.setNombre(producto.getNombre());
        response.setPrecio(producto.getPrecio());
        response.setStock(producto.getStock());
        response.setCategoria(new CategoriaResumenDto(producto.getCategoria().getId(), producto.getCategoria().getNombre()));
        return response;
    }
}
