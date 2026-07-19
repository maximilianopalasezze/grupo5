package com.minimarket.service;

import com.minimarket.dto.inventario.InventarioResponse;
import com.minimarket.dto.inventario.MovimientoInventarioRequest;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.enums.TipoMovimiento;
import com.minimarket.exception.ReglaNegocioException;
import com.minimarket.mapper.RespuestaMapper;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventarioService {

    private final InventarioRepository inventarioRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioService usuarioService;
    private final OrdenCompraService ordenCompraService;

    @Transactional(readOnly = true)
    public List<InventarioResponse> listar(Long productoId) {
        List<Inventario> movimientos = productoId == null
                ? inventarioRepository.findAllByOrderByFechaMovimientoDesc()
                : inventarioRepository.findByProductoIdOrderByFechaMovimientoDesc(productoId);
        return movimientos.stream().map(RespuestaMapper::aInventario).toList();
    }

    @Transactional
    public InventarioResponse registrar(MovimientoInventarioRequest request, String responsableUsername) {
        if (request.tipoMovimiento() == TipoMovimiento.VENTA || request.tipoMovimiento() == TipoMovimiento.ANULACION_VENTA) {
            throw new ReglaNegocioException("Los movimientos de venta y anulación son generados automáticamente");
        }
        Producto producto = productoRepository.findById(request.productoId())
                .orElseThrow(() -> new com.minimarket.exception.RecursoNoEncontradoException(
                        "Producto no encontrado con id " + request.productoId()));
        Usuario responsable = usuarioService.buscarPorUsername(responsableUsername);

        int nuevoStock = calcularNuevoStock(producto.getStock(), request.cantidad(), request.tipoMovimiento());
        validarStock(nuevoStock);
        producto.setStock(nuevoStock);

        Inventario movimiento = construirMovimiento(
                producto, request.cantidad(), request.tipoMovimiento(), request.motivo().trim(), responsable
        );
        Inventario guardado = inventarioRepository.save(movimiento);
        ordenCompraService.generarSiNecesaria(producto);
        return RespuestaMapper.aInventario(guardado);
    }

    @Transactional
    public void registrarStockInicial(Producto producto, int cantidad, Usuario responsable) {
        if (cantidad > 0) {
            inventarioRepository.save(construirMovimiento(
                    producto, cantidad, TipoMovimiento.ENTRADA, "Stock inicial del producto", responsable
            ));
        }
        ordenCompraService.generarSiNecesaria(producto);
    }

    @Transactional
    public void descontarPorVenta(Producto producto, int cantidad, Usuario responsable) {
        int nuevoStock = producto.getStock() - cantidad;
        validarStock(nuevoStock);
        producto.setStock(nuevoStock);
        inventarioRepository.save(construirMovimiento(
                producto, cantidad, TipoMovimiento.VENTA, "Salida automática por venta", responsable
        ));
        ordenCompraService.generarSiNecesaria(producto);
    }

    @Transactional
    public void reponerPorAnulacion(Producto producto, int cantidad, Usuario responsable) {
        producto.setStock(producto.getStock() + cantidad);
        inventarioRepository.save(construirMovimiento(
                producto, cantidad, TipoMovimiento.ANULACION_VENTA, "Reposición automática por anulación de venta", responsable
        ));
        ordenCompraService.generarSiNecesaria(producto);
    }

    private Inventario construirMovimiento(
            Producto producto,
            int cantidad,
            TipoMovimiento tipo,
            String motivo,
            Usuario responsable
    ) {
        return Inventario.builder()
                .producto(producto)
                .cantidad(cantidad)
                .tipoMovimiento(tipo)
                .fechaMovimiento(LocalDateTime.now())
                .motivo(motivo)
                .stockResultante(producto.getStock())
                .usuarioResponsable(responsable)
                .build();
    }

    private int calcularNuevoStock(int actual, int cantidad, TipoMovimiento tipo) {
        return switch (tipo) {
            case ENTRADA -> {
                exigirCantidadPositiva(cantidad);
                yield actual + cantidad;
            }
            case SALIDA -> {
                exigirCantidadPositiva(cantidad);
                yield actual - cantidad;
            }
            case AJUSTE -> cantidad;
            default -> throw new ReglaNegocioException("Tipo de movimiento no permitido");
        };
    }

    private void exigirCantidadPositiva(int cantidad) {
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor a cero para entradas y salidas");
        }
    }

    private void validarStock(int stock) {
        if (stock < 0) {
            throw new ReglaNegocioException("Stock insuficiente para completar el movimiento");
        }
    }
}
