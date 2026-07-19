package com.minimarket.service;

import com.minimarket.dto.venta.*;
import com.minimarket.entity.*;
import com.minimarket.entity.enums.EstadoVenta;
import com.minimarket.entity.enums.RolNombre;
import com.minimarket.entity.enums.TipoEntrega;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.exception.ReglaNegocioException;
import com.minimarket.mapper.RespuestaMapper;
import com.minimarket.repository.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VentaService {

    private final VentaRepository ventaRepository;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;
    private final InventarioService inventarioService;
    private final CarritoService carritoService;

    @Transactional
    public VentaResponse crear(VentaRequest request, Authentication authentication) {
        Usuario responsable = usuarioService.buscarPorUsername(authentication.getName());
        Usuario cliente = resolverCliente(request.usuarioId(), responsable, authentication);
        validarEntrega(request.tipoEntrega(), request.direccionEntrega());
        return procesarVenta(cliente, responsable, request.tipoEntrega(), request.direccionEntrega(), request.items());
    }

    @Transactional
    public VentaResponse checkoutCarrito(CheckoutRequest request, Authentication authentication) {
        String username = authentication.getName();
        Usuario cliente = usuarioService.buscarPorUsername(username);
        List<Carrito> carrito = carritoService.listarEntidades(username);
        if (carrito.isEmpty()) {
            throw new ReglaNegocioException("El carrito está vacío");
        }
        validarEntrega(request.tipoEntrega(), request.direccionEntrega());
        List<VentaItemRequest> items = carrito.stream()
                .map(item -> new VentaItemRequest(item.getProducto().getId(), item.getCantidad()))
                .toList();
        VentaResponse venta = procesarVenta(cliente, cliente, request.tipoEntrega(), request.direccionEntrega(), items);
        carritoService.vaciar(username);
        return venta;
    }

    @Transactional(readOnly = true)
    public List<VentaResponse> listarTodas() {
        return ventaRepository.findAllByOrderByFechaDesc().stream()
                .map(RespuestaMapper::aVenta)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VentaResponse> listarMias(String username) {
        return ventaRepository.findByUsuarioUsernameIgnoreCaseOrderByFechaDesc(username).stream()
                .map(RespuestaMapper::aVenta)
                .toList();
    }

    @Transactional(readOnly = true)
    public VentaResponse obtener(Long id, Authentication authentication) {
        Venta venta = buscarEntidad(id);
        boolean personal = venta.getUsuario().getUsername().equalsIgnoreCase(authentication.getName());
        boolean funcionario = tieneRol(authentication, RolNombre.ADMIN) || tieneRol(authentication, RolNombre.CAJERO);
        if (!personal && !funcionario) {
            throw new org.springframework.security.access.AccessDeniedException("Venta no autorizada");
        }
        return RespuestaMapper.aVenta(venta);
    }

    @Transactional
    public VentaResponse anular(Long id, String responsableUsername) {
        Venta venta = buscarEntidad(id);
        if (venta.getEstado() == EstadoVenta.ANULADA) {
            throw new ReglaNegocioException("La venta ya se encuentra anulada");
        }
        Usuario responsable = usuarioService.buscarPorUsername(responsableUsername);
        venta.getDetalles().forEach(detalle ->
                inventarioService.reponerPorAnulacion(detalle.getProducto(), detalle.getCantidad(), responsable)
        );
        venta.setEstado(EstadoVenta.ANULADA);
        return RespuestaMapper.aVenta(venta);
    }

    private VentaResponse procesarVenta(
            Usuario cliente,
            Usuario responsable,
            TipoEntrega tipoEntrega,
            String direccion,
            List<VentaItemRequest> items
    ) {
        Venta venta = Venta.builder()
                .usuario(cliente)
                .fecha(LocalDateTime.now())
                .total(BigDecimal.ZERO)
                .estado(EstadoVenta.COMPLETADA)
                .tipoEntrega(tipoEntrega)
                .direccionEntrega(limpiar(direccion))
                .build();

        BigDecimal total = BigDecimal.ZERO;
        for (VentaItemRequest item : items) {
            Producto producto = productoService.buscarEntidad(item.productoId());
            validarProductoVenta(producto, item.cantidad());
            BigDecimal precio = producto.getPrecioFinal();
            BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(item.cantidad()));

            inventarioService.descontarPorVenta(producto, item.cantidad(), responsable);
            venta.agregarDetalle(DetalleVenta.builder()
                    .producto(producto)
                    .cantidad(item.cantidad())
                    .precioUnitario(precio)
                    .subtotal(subtotal)
                    .build());
            total = total.add(subtotal);
        }
        venta.setTotal(total);
        return RespuestaMapper.aVenta(ventaRepository.save(venta));
    }

    private Usuario resolverCliente(Long usuarioId, Usuario responsable, Authentication authentication) {
        boolean funcionario = tieneRol(authentication, RolNombre.ADMIN) || tieneRol(authentication, RolNombre.CAJERO);
        if (!funcionario || usuarioId == null) {
            return responsable;
        }
        return usuarioService.buscarEntidad(usuarioId);
    }

    private void validarProductoVenta(Producto producto, int cantidad) {
        if (!Boolean.TRUE.equals(producto.getActivo())) {
            throw new ReglaNegocioException("El producto " + producto.getNombre() + " está inactivo");
        }
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor a cero");
        }
        if (producto.getStock() < cantidad) {
            throw new ReglaNegocioException(
                    "Stock insuficiente para " + producto.getNombre() + ". Disponible: " + producto.getStock()
            );
        }
    }

    private void validarEntrega(TipoEntrega tipo, String direccion) {
        if (tipo == TipoEntrega.DESPACHO_DOMICILIO && (direccion == null || direccion.isBlank())) {
            throw new ReglaNegocioException("La dirección es obligatoria para despacho a domicilio");
        }
    }

    private Venta buscarEntidad(Long id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Venta no encontrada con id " + id));
    }

    private boolean tieneRol(Authentication authentication, RolNombre rol) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + rol.name()));
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
