package com.minimarket.controller;

import com.minimarket.dto.*;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.exception.BadRequestException;
import com.minimarket.exception.ResourceNotFoundException;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.InventarioService;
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

import java.util.Date;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/inventario")
@Tag(name = "Inventario", description = "Registro y consulta de movimientos de stock con enlaces HATEOAS")
@SecurityRequirement(name = "basicAuth")
public class InventarioController {

    @Autowired
    private InventarioService inventarioService;

    @Autowired
    private ProductoRepository productoRepository;

    @GetMapping
    @Operation(summary = "Listar movimientos de inventario", description = "Obtiene todos los movimientos de stock registrados en el sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movimientos obtenidos correctamente")
    })
    public CollectionModel<EntityModel<InventarioResponse>> listarMovimientosDeInventario() {
        List<EntityModel<InventarioResponse>> movimientos = inventarioService.findAll().stream()
                .map(this::toInventarioModel)
                .toList();
        return CollectionModel.of(movimientos,
                linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener movimiento por identificador", description = "Consulta un movimiento de inventario especifico mediante su identificador unico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movimiento encontrado"),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EntityModel<InventarioResponse> obtenerMovimientoPorId(
            @Parameter(description = "Identificador unico del movimiento", example = "1") @PathVariable Long id) {
        return toInventarioModel(buscarInventario(id));
    }

    @PostMapping
    @Operation(summary = "Registrar movimiento", description = "Registra una entrada o salida de stock para un producto existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Movimiento registrado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<EntityModel<InventarioResponse>> registrarMovimiento(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del movimiento de inventario",
                    required = true,
                    content = @Content(schema = @Schema(implementation = InventarioRequest.class), examples = @ExampleObject(value = "{\"productoId\":1,\"cantidad\":10,\"tipoMovimiento\":\"ENTRADA\"}")))
            @RequestBody InventarioRequest request) {
        validarInventarioRequest(request);
        Inventario inventario = new Inventario();
        aplicarInventarioRequest(inventario, request);
        Inventario guardado = inventarioService.save(inventario);
        return ResponseEntity.status(HttpStatus.CREATED).body(toInventarioModel(guardado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar movimiento", description = "Actualiza los datos de un movimiento de inventario existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movimiento actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Movimiento o producto no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EntityModel<InventarioResponse> actualizarMovimiento(
            @Parameter(description = "Identificador unico del movimiento", example = "1") @PathVariable Long id,
            @RequestBody InventarioRequest request) {
        validarInventarioRequest(request);
        Inventario inventario = buscarInventario(id);
        aplicarInventarioRequest(inventario, request);
        Inventario actualizado = inventarioService.save(inventario);
        return toInventarioModel(actualizado);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar movimiento", description = "Elimina un movimiento de inventario existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Movimiento eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> eliminarMovimiento(
            @Parameter(description = "Identificador unico del movimiento", example = "1") @PathVariable Long id) {
        Inventario inventario = buscarInventario(id);
        inventarioService.deleteById(inventario.getId());
        return ResponseEntity.noContent().build();
    }

    private Inventario buscarInventario(Long id) {
        Inventario inventario = inventarioService.findById(id);
        if (inventario == null) {
            throw new ResourceNotFoundException("No existe un movimiento de inventario con id " + id);
        }
        return inventario;
    }

    private void validarInventarioRequest(InventarioRequest request) {
        if (request.getProductoId() == null) {
            throw new BadRequestException("El producto es obligatorio");
        }
        if (request.getCantidad() == null || request.getCantidad() <= 0) {
            throw new BadRequestException("La cantidad debe ser mayor que cero");
        }
        if (request.getTipoMovimiento() == null || request.getTipoMovimiento().isBlank()) {
            throw new BadRequestException("El tipo de movimiento es obligatorio");
        }
    }

    private void aplicarInventarioRequest(Inventario inventario, InventarioRequest request) {
        Producto producto = productoRepository.findById(request.getProductoId())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un producto con id " + request.getProductoId()));
        inventario.setProducto(producto);
        inventario.setCantidad(request.getCantidad());
        inventario.setTipoMovimiento(request.getTipoMovimiento());
        inventario.setFechaMovimiento(request.getFechaMovimiento() != null ? request.getFechaMovimiento() : new Date());
    }

    private EntityModel<InventarioResponse> toInventarioModel(Inventario inventario) {
        InventarioResponse response = new InventarioResponse();
        response.setId(inventario.getId());
        response.setCantidad(inventario.getCantidad());
        response.setTipoMovimiento(inventario.getTipoMovimiento());
        response.setFechaMovimiento(inventario.getFechaMovimiento());
        response.setProducto(new ProductoResumenDto(inventario.getProducto().getId(), inventario.getProducto().getNombre(), inventario.getProducto().getPrecio()));
        return EntityModel.of(response,
                linkTo(methodOn(InventarioController.class).obtenerMovimientoPorId(inventario.getId())).withSelfRel(),
                linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario()).withRel("inventario"),
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(inventario.getProducto().getId())).withRel("producto"));
    }
}
