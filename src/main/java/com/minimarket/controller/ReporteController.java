package com.minimarket.controller;

import com.minimarket.dto.producto.ProductoResponse;
import com.minimarket.dto.reporte.ProductoVentaResponse;
import com.minimarket.dto.reporte.ResumenVentasResponse;
import com.minimarket.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Reportes", description = "Indicadores para administración y reposición")
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping("/productos-mas-vendidos")
    @Operation(summary = "Ranking de productos más vendidos")
    public CollectionModel<ProductoVentaResponse> productosMasVendidos(
            @RequestParam(defaultValue = "10") int limite
    ) {
        return CollectionModel.of(reporteService.productosMasVendidos(limite),
                linkTo(methodOn(ReporteController.class).productosMasVendidos(limite)).withSelfRel(),
                linkTo(methodOn(ReporteController.class).productosMenosVendidos(limite)).withRel("productos-menos-vendidos"),
                linkTo(methodOn(ReporteController.class).resumenVentas()).withRel("resumen-ventas")
        );
    }

    @GetMapping("/productos-menos-vendidos")
    @Operation(summary = "Ranking de productos menos vendidos", description = "Incluye productos activos sin ventas")
    public CollectionModel<ProductoVentaResponse> productosMenosVendidos(
            @RequestParam(defaultValue = "10") int limite
    ) {
        return CollectionModel.of(reporteService.productosMenosVendidos(limite),
                linkTo(methodOn(ReporteController.class).productosMenosVendidos(limite)).withSelfRel(),
                linkTo(methodOn(ReporteController.class).productosMasVendidos(limite)).withRel("productos-mas-vendidos"),
                linkTo(methodOn(ReporteController.class).resumenVentas()).withRel("resumen-ventas")
        );
    }

    @GetMapping("/bajo-stock")
    @Operation(summary = "Productos con stock igual o menor al límite")
    public CollectionModel<EntityModel<ProductoResponse>> bajoStock(
            @RequestParam(required = false) Integer limite
    ) {
        List<EntityModel<ProductoResponse>> modelos = reporteService.productosBajoStock(limite).stream()
                .map(producto -> EntityModel.of(producto,
                        linkTo(methodOn(ProductoController.class).obtener(producto.id())).withRel("producto"),
                        linkTo(methodOn(InventarioController.class).listar(producto.id())).withRel("movimientos")
                )).toList();
        return CollectionModel.of(modelos,
                linkTo(methodOn(ReporteController.class).bajoStock(limite)).withSelfRel()
        );
    }

    @GetMapping("/resumen-ventas")
    @Operation(summary = "Resumen de ventas completadas, anuladas e ingresos")
    public EntityModel<ResumenVentasResponse> resumenVentas() {
        return EntityModel.of(reporteService.resumenVentas(),
                linkTo(methodOn(ReporteController.class).resumenVentas()).withSelfRel(),
                linkTo(methodOn(ReporteController.class).productosMasVendidos(10)).withRel("productos-mas-vendidos"),
                linkTo(methodOn(ReporteController.class).productosMenosVendidos(10)).withRel("productos-menos-vendidos")
        );
    }
}
