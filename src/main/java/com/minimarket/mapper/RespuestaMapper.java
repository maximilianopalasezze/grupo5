package com.minimarket.mapper;

import com.minimarket.dto.carrito.CarritoItemResponse;
import com.minimarket.dto.carrito.CarritoResponse;
import com.minimarket.dto.categoria.CategoriaResponse;
import com.minimarket.dto.inventario.InventarioResponse;
import com.minimarket.dto.producto.ProductoResponse;
import com.minimarket.dto.usuario.UsuarioResponse;
import com.minimarket.dto.venta.DetalleVentaResponse;
import com.minimarket.dto.venta.VentaResponse;
import com.minimarket.entity.*;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class RespuestaMapper {

    private RespuestaMapper() {}

    public static CategoriaResponse aCategoria(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(), categoria.getNombre(), categoria.getDescripcion(), categoria.getActivo()
        );
    }

    public static ProductoResponse aProducto(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getPorcentajeDescuento(),
                producto.getPrecioFinal(),
                producto.getStock(),
                producto.getStockMinimo(),
                producto.getActivo() && producto.getStock() > 0,
                producto.getStock() <= producto.getStockMinimo(),
                producto.getActivo(),
                aCategoria(producto.getCategoria())
        );
    }

    public static UsuarioResponse aUsuario(Usuario usuario) {
        Set<String> roles = usuario.getRoles().stream()
                .map(rol -> rol.getNombre().name())
                .collect(Collectors.toCollection(java.util.TreeSet::new));
        return new UsuarioResponse(
                usuario.getId(), usuario.getUsername(), usuario.getNombre(), usuario.getEmail(),
                usuario.getActivo(), roles
        );
    }

    public static InventarioResponse aInventario(Inventario inventario) {
        return new InventarioResponse(
                inventario.getId(),
                inventario.getProducto().getId(),
                inventario.getProducto().getNombre(),
                inventario.getCantidad(),
                inventario.getTipoMovimiento(),
                inventario.getFechaMovimiento(),
                inventario.getMotivo(),
                inventario.getStockResultante(),
                inventario.getUsuarioResponsable() == null ? "SISTEMA" : inventario.getUsuarioResponsable().getUsername()
        );
    }

    public static CarritoResponse aCarrito(String username, List<Carrito> items) {
        List<CarritoItemResponse> respuestas = items.stream()
                .sorted(Comparator.comparing(Carrito::getId))
                .map(RespuestaMapper::aCarritoItem)
                .toList();
        BigDecimal total = respuestas.stream()
                .map(CarritoItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CarritoResponse(username, respuestas, total);
    }

    private static CarritoItemResponse aCarritoItem(Carrito item) {
        BigDecimal precio = item.getProducto().getPrecioFinal();
        return new CarritoItemResponse(
                item.getId(),
                item.getProducto().getId(),
                item.getProducto().getNombre(),
                precio,
                item.getCantidad(),
                precio.multiply(BigDecimal.valueOf(item.getCantidad())),
                item.getProducto().getStock()
        );
    }

    public static VentaResponse aVenta(Venta venta) {
        List<DetalleVentaResponse> detalles = venta.getDetalles().stream()
                .map(RespuestaMapper::aDetalleVenta)
                .toList();
        return new VentaResponse(
                venta.getId(),
                venta.getUsuario().getId(),
                venta.getUsuario().getUsername(),
                venta.getFecha(),
                venta.getTotal(),
                venta.getEstado(),
                venta.getTipoEntrega(),
                venta.getDireccionEntrega(),
                detalles
        );
    }

    private static DetalleVentaResponse aDetalleVenta(DetalleVenta detalle) {
        return new DetalleVentaResponse(
                detalle.getId(), detalle.getProducto().getId(), detalle.getProducto().getNombre(),
                detalle.getCantidad(), detalle.getPrecioUnitario(), detalle.getSubtotal()
        );
    }
}
