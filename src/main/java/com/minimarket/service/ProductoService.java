package com.minimarket.service;

import com.minimarket.dto.producto.ProductoRequest;
import com.minimarket.dto.producto.ProductoResponse;
import com.minimarket.dto.producto.ProductoUpdateRequest;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.mapper.RespuestaMapper;
import com.minimarket.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;
    private final InventarioService inventarioService;

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String nombre, Long categoriaId, Boolean soloDisponibles) {
        String filtro = nombre == null ? null : nombre.trim().toLowerCase(Locale.ROOT);
        return productoRepository.findAll().stream()
                .filter(p -> filtro == null || p.getNombre().toLowerCase(Locale.ROOT).contains(filtro))
                .filter(p -> categoriaId == null || p.getCategoria().getId().equals(categoriaId))
                .filter(p -> !Boolean.TRUE.equals(soloDisponibles) || (p.getActivo() && p.getStock() > 0))
                .sorted(java.util.Comparator.comparing(Producto::getNombre))
                .map(RespuestaMapper::aProducto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return RespuestaMapper.aProducto(buscarEntidad(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request, String responsableUsername) {
        Categoria categoria = categoriaService.buscarEntidad(request.categoriaId());
        Producto producto = Producto.builder()
                .nombre(request.nombre().trim())
                .descripcion(limpiar(request.descripcion()))
                .precio(request.precio())
                .porcentajeDescuento(valorDescuento(request.porcentajeDescuento()))
                .stock(request.stock())
                .stockMinimo(request.stockMinimo())
                .activo(request.activo() == null || request.activo())
                .categoria(categoria)
                .build();
        Producto guardado = productoRepository.save(producto);
        Usuario responsable = usuarioService.buscarPorUsername(responsableUsername);
        inventarioService.registrarStockInicial(guardado, guardado.getStock(), responsable);
        return RespuestaMapper.aProducto(guardado);
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoUpdateRequest request) {
        Producto producto = buscarEntidad(id);
        Categoria categoria = categoriaService.buscarEntidad(request.categoriaId());

        producto.setNombre(request.nombre().trim());
        producto.setDescripcion(limpiar(request.descripcion()));
        producto.setPrecio(request.precio());
        producto.setPorcentajeDescuento(valorDescuento(request.porcentajeDescuento()));
        producto.setStockMinimo(request.stockMinimo());
        producto.setCategoria(categoria);
        if (request.activo() != null) {
            producto.setActivo(request.activo());
        }
        // El stock se modifica exclusivamente mediante Inventario para mantener trazabilidad.
        return RespuestaMapper.aProducto(producto);
    }

    @Transactional
    public void desactivar(Long id) {
        Producto producto = buscarEntidad(id);
        producto.setActivo(false);
    }

    public Producto buscarEntidad(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id " + id));
    }

    private BigDecimal valorDescuento(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
