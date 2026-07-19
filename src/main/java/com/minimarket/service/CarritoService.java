package com.minimarket.service;

import com.minimarket.dto.carrito.*;
import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.exception.ReglaNegocioException;
import com.minimarket.mapper.RespuestaMapper;
import com.minimarket.repository.CarritoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final ProductoService productoService;
    private final UsuarioService usuarioService;

    @Transactional(readOnly = true)
    public CarritoResponse obtener(String username) {
        return RespuestaMapper.aCarrito(username, listarEntidades(username));
    }

    @Transactional
    public CarritoResponse agregar(String username, CarritoItemRequest request) {
        Usuario usuario = usuarioService.buscarPorUsername(username);
        Producto producto = productoService.buscarEntidad(request.productoId());
        validarProducto(producto, request.cantidad());

        Carrito item = carritoRepository
                .findByUsuarioUsernameIgnoreCaseAndProductoId(username, request.productoId())
                .orElseGet(() -> Carrito.builder().usuario(usuario).producto(producto).cantidad(0).build());

        int nuevaCantidad = item.getCantidad() + request.cantidad();
        validarCantidad(producto, nuevaCantidad);
        item.setCantidad(nuevaCantidad);
        carritoRepository.save(item);
        return obtener(username);
    }

    @Transactional
    public CarritoResponse actualizar(String username, Long itemId, ActualizarCantidadRequest request) {
        Carrito item = carritoRepository.findByIdAndUsuarioUsernameIgnoreCase(itemId, username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Ítem de carrito no encontrado"));
        validarCantidad(item.getProducto(), request.cantidad());
        item.setCantidad(request.cantidad());
        return obtener(username);
    }

    @Transactional
    public CarritoResponse eliminar(String username, Long itemId) {
        Carrito item = carritoRepository.findByIdAndUsuarioUsernameIgnoreCase(itemId, username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Ítem de carrito no encontrado"));
        carritoRepository.delete(item);
        return obtener(username);
    }

    @Transactional
    public void vaciar(String username) {
        carritoRepository.deleteByUsuarioUsernameIgnoreCase(username);
    }

    public List<Carrito> listarEntidades(String username) {
        return carritoRepository.findByUsuarioUsernameIgnoreCaseOrderByIdAsc(username);
    }

    private void validarProducto(Producto producto, int cantidad) {
        if (!Boolean.TRUE.equals(producto.getActivo())) {
            throw new ReglaNegocioException("El producto no está disponible para la venta");
        }
        validarCantidad(producto, cantidad);
    }

    private void validarCantidad(Producto producto, int cantidad) {
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor a cero");
        }
        if (cantidad > producto.getStock()) {
            throw new ReglaNegocioException(
                    "Stock insuficiente para " + producto.getNombre() + ". Disponible: " + producto.getStock()
            );
        }
    }
}
