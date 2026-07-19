package com.minimarket.service;

import com.minimarket.dto.producto.ProductoRequest;
import com.minimarket.dto.producto.ProductoResponse;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private CategoriaService categoriaService;
    @Mock
    private UsuarioService usuarioService;
    @Mock
    private InventarioService inventarioService;
    @InjectMocks
    private ProductoService productoService;

    @Test
    void crearProductoRegistraStockInicial() {
        Categoria categoria = Categoria.builder().id(1L).nombre("Abarrotes").activo(true).build();
        Usuario admin = Usuario.builder().id(1L).username("admin").build();
        ProductoRequest request = new ProductoRequest(
                "Arroz 1 kg", "Arroz grado 1", new BigDecimal("1490"), BigDecimal.ZERO,
                20, 5, 1L, true
        );

        when(categoriaService.buscarEntidad(1L)).thenReturn(categoria);
        when(usuarioService.buscarPorUsername("admin")).thenReturn(admin);
        when(productoRepository.save(any(Producto.class))).thenAnswer(i -> {
            Producto producto = i.getArgument(0);
            producto.setId(10L);
            return producto;
        });

        ProductoResponse response = productoService.crear(request, "admin");

        assertEquals(10L, response.id());
        assertEquals(new BigDecimal("1490.00"), response.precioFinal());
        assertEquals(20, response.stock());
        verify(inventarioService).registrarStockInicial(any(Producto.class), eq(20), eq(admin));
    }
}
