package com.minimarket.controller;

import com.minimarket.dto.ApiError;
import com.minimarket.dto.CategoriaResumenDto;
import com.minimarket.dto.ProductoRequest;
import com.minimarket.dto.ProductoResponse;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.service.CategoriaService;
import com.minimarket.service.ProductoService;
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
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Operaciones CRUD para administrar el catálogo de productos del minimarket")
@SecurityRequirement(name = "basicAuth")
public class ProductoController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    public ProductoController(ProductoService productoService, CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @Operation(
            summary = "Listar productos",
            description = "Obtiene todos los productos registrados, incluyendo un resumen de la categoría asociada."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Productos obtenidos correctamente",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = ProductoResponse.class)))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Autenticación requerida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            )
    })
    @GetMapping
    public List<ProductoResponse> listarProductos() {
        return productoService.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Operation(
            summary = "Obtener producto por identificador",
            description = "Consulta un producto específico mediante su identificador único."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductoResponse.class))),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
                            examples = @ExampleObject(value = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"No existe un producto con id 99\",\"path\":\"/api/productos/99\"}")))
    })
    @GetMapping("/{id}")
    public ProductoResponse obtenerProductoPorId(
            @Parameter(description = "Identificador único del producto", required = true, example = "1")
            @PathVariable Long id) {
        return toResponse(obtenerProducto(id));
    }

    @Operation(
            summary = "Crear producto",
            description = "Registra un producto nuevo. El valor categoriaId debe corresponder a una categoría existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado correctamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductoResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Categoría no encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping
    public ResponseEntity<ProductoResponse> guardarProducto(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Información del producto que se desea registrar",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductoRequest.class),
                            examples = @ExampleObject(value = "{\"nombre\":\"Agua mineral 1.5 L\",\"precio\":1290.0,\"stock\":35,\"categoriaId\":1}"))
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody ProductoRequest request) {

        Producto producto = new Producto();
        aplicarDatos(request, producto);
        Producto guardado = productoService.save(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(guardado));
    }

    @Operation(
            summary = "Actualizar producto",
            description = "Modifica los datos de un producto existente mediante su identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductoResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Producto o categoría no encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @PutMapping("/{id}")
    public ProductoResponse actualizarProducto(
            @Parameter(description = "Identificador único del producto", required = true, example = "1")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Datos actualizados del producto",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductoRequest.class),
                            examples = @ExampleObject(value = "{\"nombre\":\"Agua mineral sin gas 1.5 L\",\"precio\":1390.0,\"stock\":40,\"categoriaId\":1}"))
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody ProductoRequest request) {

        Producto producto = obtenerProducto(id);
        aplicarDatos(request, producto);
        return toResponse(productoService.save(producto));
    }

    @Operation(
            summary = "Eliminar producto",
            description = "Elimina un producto existente. La respuesta exitosa no incluye cuerpo."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado correctamente"),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(
            @Parameter(description = "Identificador único del producto", required = true, example = "1")
            @PathVariable Long id) {
        productoService.deleteById(obtenerProducto(id).getId());
        return ResponseEntity.noContent().build();
    }

    private Producto obtenerProducto(Long id) {
        Producto producto = productoService.findById(id);
        if (producto == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un producto con id " + id);
        }
        return producto;
    }

    private void aplicarDatos(ProductoRequest request, Producto producto) {
        Categoria categoria = categoriaService.findById(request.categoriaId());
        if (categoria == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe una categoría con id " + request.categoriaId());
        }
        producto.setNombre(request.nombre());
        producto.setPrecio(request.precio());
        producto.setStock(request.stock());
        producto.setCategoria(categoria);
    }

    private ProductoResponse toResponse(Producto producto) {
        Categoria categoria = producto.getCategoria();
        CategoriaResumenDto categoriaDto = new CategoriaResumenDto(categoria.getId(), categoria.getNombre());
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio(),
                producto.getStock(),
                categoriaDto
        );
    }
}
