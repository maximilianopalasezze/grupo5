package com.minimarket.service;

import com.minimarket.entity.OrdenCompra;
import com.minimarket.entity.Producto;
import com.minimarket.entity.enums.EstadoOrdenCompra;
import com.minimarket.repository.OrdenCompraRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrdenCompraServiceTest {

    @Mock
    private OrdenCompraRepository ordenCompraRepository;

    @Test
    void generaOrdenCuandoStockAlcanzaMinimo() {
        OrdenCompraService service = new OrdenCompraService(ordenCompraRepository);
        Producto producto = Producto.builder()
                .id(1L)
                .nombre("Arroz")
                .precio(new BigDecimal("1490"))
                .stock(3)
                .stockMinimo(5)
                .activo(true)
                .build();
        when(ordenCompraRepository.findFirstByProductoIdAndEstadoOrderByFechaGeneracionDesc(
                1L, EstadoOrdenCompra.PENDIENTE
        )).thenReturn(Optional.empty());

        service.generarSiNecesaria(producto);

        ArgumentCaptor<OrdenCompra> captor = ArgumentCaptor.forClass(OrdenCompra.class);
        verify(ordenCompraRepository).save(captor.capture());
        OrdenCompra orden = captor.getValue();
        assertEquals(7, orden.getCantidadSugerida());
        assertEquals(EstadoOrdenCompra.PENDIENTE, orden.getEstado());
    }

    @Test
    void noDuplicaOrdenPendienteDelMismoProducto() {
        OrdenCompraService service = new OrdenCompraService(ordenCompraRepository);
        Producto producto = Producto.builder()
                .id(1L)
                .nombre("Arroz")
                .precio(new BigDecimal("1490"))
                .stock(2)
                .stockMinimo(5)
                .activo(true)
                .build();
        when(ordenCompraRepository.findFirstByProductoIdAndEstadoOrderByFechaGeneracionDesc(
                1L, EstadoOrdenCompra.PENDIENTE
        )).thenReturn(Optional.of(OrdenCompra.builder().id(10L).build()));

        service.generarSiNecesaria(producto);

        verify(ordenCompraRepository, never()).save(any());
    }
}
