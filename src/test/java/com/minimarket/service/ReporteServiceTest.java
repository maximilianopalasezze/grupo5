package com.minimarket.service;

import com.minimarket.dto.reporte.ProductoVentaResponse;
import com.minimarket.entity.Producto;
import com.minimarket.entity.enums.EstadoVenta;
import com.minimarket.repository.DetalleVentaRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.ProductoVentaProjection;
import com.minimarket.repository.VentaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock private DetalleVentaRepository detalleVentaRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private VentaRepository ventaRepository;
    @Mock private ProductoVentaProjection ventaArroz;

    @Test
    void menosVendidosIncluyeProductosSinVentasYOrdenaAscendente() {
        ReporteService service = new ReporteService(
                detalleVentaRepository, productoRepository, ventaRepository
        );
        Producto arroz = Producto.builder().id(1L).nombre("Arroz").activo(true).build();
        Producto agua = Producto.builder().id(2L).nombre("Agua").activo(true).build();

        when(ventaArroz.getProductoId()).thenReturn(1L);
        when(ventaArroz.getUnidadesVendidas()).thenReturn(8L);
        when(ventaArroz.getIngresosGenerados()).thenReturn(new BigDecimal("12000"));
        when(detalleVentaRepository.obtenerProductosMasVendidos(
                eq(EstadoVenta.COMPLETADA), isA(Pageable.class)
        )).thenReturn(List.of(ventaArroz));
        when(productoRepository.findAllByActivoTrueOrderByNombreAsc()).thenReturn(List.of(agua, arroz));

        List<ProductoVentaResponse> resultado = service.productosMenosVendidos(10);

        assertEquals(2, resultado.size());
        assertEquals("Agua", resultado.get(0).productoNombre());
        assertEquals(0L, resultado.get(0).unidadesVendidas());
        assertEquals("Arroz", resultado.get(1).productoNombre());
        assertEquals(8L, resultado.get(1).unidadesVendidas());
    }
}
