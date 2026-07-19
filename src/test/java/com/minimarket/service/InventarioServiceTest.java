package com.minimarket.service;

import com.minimarket.dto.inventario.InventarioResponse;
import com.minimarket.dto.inventario.MovimientoInventarioRequest;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.enums.TipoMovimiento;
import com.minimarket.exception.ReglaNegocioException;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {

    @Mock
    private InventarioRepository inventarioRepository;
    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private UsuarioService usuarioService;
    @Mock
    private OrdenCompraService ordenCompraService;

    private InventarioService inventarioService;
    private Producto producto;
    private Usuario responsable;

    @BeforeEach
    void setUp() {
        inventarioService = new InventarioService(inventarioRepository, productoRepository, usuarioService, ordenCompraService);
        producto = Producto.builder()
                .id(1L).nombre("Arroz").precio(new BigDecimal("1500"))
                .stock(10).stockMinimo(3).activo(true).build();
        responsable = Usuario.builder().id(1L).username("admin").build();
    }

    @Test
    void entradaIncrementaStockYRegistraTrazabilidad() {
        MovimientoInventarioRequest request = new MovimientoInventarioRequest(
                1L, TipoMovimiento.ENTRADA, 5, "Reposición proveedor"
        );
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(usuarioService.buscarPorUsername("admin")).thenReturn(responsable);
        when(inventarioRepository.save(any(Inventario.class))).thenAnswer(i -> {
            Inventario movimiento = i.getArgument(0);
            movimiento.setId(100L);
            return movimiento;
        });

        InventarioResponse response = inventarioService.registrar(request, "admin");

        assertEquals(15, producto.getStock());
        assertEquals(15, response.stockResultante());
        assertEquals(TipoMovimiento.ENTRADA, response.tipoMovimiento());
        verify(inventarioRepository).save(any(Inventario.class));
        verify(ordenCompraService).generarSiNecesaria(producto);
    }

    @Test
    void salidaMayorAlStockEsRechazada() {
        MovimientoInventarioRequest request = new MovimientoInventarioRequest(
                1L, TipoMovimiento.SALIDA, 20, "Producto vencido"
        );
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(usuarioService.buscarPorUsername("admin")).thenReturn(responsable);

        ReglaNegocioException ex = assertThrows(
                ReglaNegocioException.class,
                () -> inventarioService.registrar(request, "admin")
        );

        assertTrue(ex.getMessage().contains("Stock insuficiente"));
        assertEquals(10, producto.getStock());
        verify(inventarioRepository, never()).save(any());
    }

    @Test
    void movimientoVentaManualEsRechazado() {
        MovimientoInventarioRequest request = new MovimientoInventarioRequest(
                1L, TipoMovimiento.VENTA, 1, "Intento manual"
        );
        assertThrows(ReglaNegocioException.class,
                () -> inventarioService.registrar(request, "admin"));
        verifyNoInteractions(productoRepository, usuarioService, inventarioRepository, ordenCompraService);
    }
}
