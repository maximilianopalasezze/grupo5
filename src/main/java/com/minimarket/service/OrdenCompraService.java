package com.minimarket.service;

import com.minimarket.dto.ordencompra.OrdenCompraResponse;
import com.minimarket.entity.OrdenCompra;
import com.minimarket.entity.Producto;
import com.minimarket.entity.enums.EstadoOrdenCompra;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.exception.ReglaNegocioException;
import com.minimarket.repository.OrdenCompraRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrdenCompraService {

    private final OrdenCompraRepository ordenCompraRepository;

    @Transactional
    public void generarSiNecesaria(Producto producto) {
        if (!Boolean.TRUE.equals(producto.getActivo()) || producto.getStock() > producto.getStockMinimo()) {
            return;
        }

        boolean existePendiente = ordenCompraRepository
                .findFirstByProductoIdAndEstadoOrderByFechaGeneracionDesc(
                        producto.getId(), EstadoOrdenCompra.PENDIENTE
                )
                .isPresent();
        if (existePendiente) {
            return;
        }

        int objetivoReposicion = Math.max(producto.getStockMinimo() * 2, producto.getStockMinimo() + 1);
        int cantidadSugerida = Math.max(objetivoReposicion - producto.getStock(), 1);

        ordenCompraRepository.save(OrdenCompra.builder()
                .producto(producto)
                .cantidadSugerida(cantidadSugerida)
                .fechaGeneracion(LocalDateTime.now())
                .estado(EstadoOrdenCompra.PENDIENTE)
                .motivo("Generada automáticamente por stock igual o inferior al mínimo")
                .build());
    }

    @Transactional(readOnly = true)
    public List<OrdenCompraResponse> listar() {
        return ordenCompraRepository.findAllByOrderByFechaGeneracionDesc().stream()
                .map(this::aResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrdenCompraResponse obtener(Long id) {
        return aResponse(buscarEntidad(id));
    }

    @Transactional
    public OrdenCompraResponse actualizarEstado(Long id, EstadoOrdenCompra nuevoEstado) {
        OrdenCompra orden = buscarEntidad(id);
        if (orden.getEstado() == EstadoOrdenCompra.RECIBIDA && nuevoEstado != EstadoOrdenCompra.RECIBIDA) {
            throw new ReglaNegocioException("Una orden recibida no puede volver a un estado anterior");
        }
        orden.setEstado(nuevoEstado);
        return aResponse(orden);
    }

    private OrdenCompra buscarEntidad(Long id) {
        return ordenCompraRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden de compra no encontrada con id " + id));
    }

    private OrdenCompraResponse aResponse(OrdenCompra orden) {
        Producto producto = orden.getProducto();
        return new OrdenCompraResponse(
                orden.getId(),
                producto.getId(),
                producto.getNombre(),
                producto.getStock(),
                producto.getStockMinimo(),
                orden.getCantidadSugerida(),
                orden.getFechaGeneracion(),
                orden.getEstado(),
                orden.getMotivo()
        );
    }
}
