package com.minimarket.service;

import com.minimarket.dto.venta.VentaItemRequest;
import com.minimarket.dto.venta.VentaRequest;
import com.minimarket.dto.venta.VentaResponse;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.entity.enums.TipoEntrega;
import com.minimarket.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock private VentaRepository ventaRepository;
    @Mock private UsuarioService usuarioService;
    @Mock private ProductoService productoService;
    @Mock private InventarioService inventarioService;
    @Mock private CarritoService carritoService;

    private VentaService ventaService;

    @BeforeEach
    void setUp() {
        ventaService = new VentaService(
                ventaRepository, usuarioService, productoService, inventarioService, carritoService
        );
    }

    @Test
    void crearVentaCalculaTotalYDescuentaStock() {
        Usuario cliente = Usuario.builder().id(7L).username("cliente").build();
        Producto producto = Producto.builder()
                .id(3L).nombre("Agua").precio(new BigDecimal("1000"))
                .porcentajeDescuento(new BigDecimal("10"))
                .stock(20).stockMinimo(5).activo(true).build();
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "cliente", "", List.of(new SimpleGrantedAuthority("ROLE_CLIENTE"))
        );
        VentaRequest request = new VentaRequest(
                null, TipoEntrega.RETIRO_TIENDA, null,
                List.of(new VentaItemRequest(3L, 2))
        );

        when(usuarioService.buscarPorUsername("cliente")).thenReturn(cliente);
        when(productoService.buscarEntidad(3L)).thenReturn(producto);
        when(ventaRepository.save(any(Venta.class))).thenAnswer(i -> {
            Venta venta = i.getArgument(0);
            venta.setId(50L);
            return venta;
        });

        VentaResponse response = ventaService.crear(request, auth);

        assertEquals(50L, response.id());
        assertEquals(new BigDecimal("1800.00"), response.total());
        assertEquals(1, response.detalles().size());
        verify(inventarioService).descontarPorVenta(producto, 2, cliente);
        verify(ventaRepository).save(any(Venta.class));
    }
}
