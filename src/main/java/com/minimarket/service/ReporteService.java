package com.minimarket.service;

import com.minimarket.dto.producto.ProductoResponse;
import com.minimarket.dto.reporte.ProductoVentaResponse;
import com.minimarket.dto.reporte.ResumenVentasResponse;
import com.minimarket.entity.enums.EstadoVenta;
import com.minimarket.mapper.RespuestaMapper;
import com.minimarket.repository.DetalleVentaRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.ProductoVentaProjection;
import com.minimarket.repository.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final DetalleVentaRepository detalleVentaRepository;
    private final ProductoRepository productoRepository;
    private final VentaRepository ventaRepository;

    @Transactional(readOnly = true)
    public List<ProductoVentaResponse> productosMasVendidos(int limite) {
        int limiteSeguro = Math.max(1, Math.min(limite, 50));
        return detalleVentaRepository
                .obtenerProductosMasVendidos(EstadoVenta.COMPLETADA, PageRequest.of(0, limiteSeguro))
                .stream()
                .map(p -> new ProductoVentaResponse(
                        p.getProductoId(), p.getProductoNombre(), p.getUnidadesVendidas(), p.getIngresosGenerados()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoVentaResponse> productosMenosVendidos(int limite) {
        int limiteSeguro = Math.max(1, Math.min(limite, 50));
        Map<Long, ProductoVentaProjection> ventasPorProducto = detalleVentaRepository
                .obtenerProductosMasVendidos(EstadoVenta.COMPLETADA, Pageable.unpaged())
                .stream()
                .collect(Collectors.toMap(
                        ProductoVentaProjection::getProductoId,
                        Function.identity()
                ));

        return productoRepository.findAllByActivoTrueOrderByNombreAsc().stream()
                .map(producto -> {
                    ProductoVentaProjection venta = ventasPorProducto.get(producto.getId());
                    return new ProductoVentaResponse(
                            producto.getId(),
                            producto.getNombre(),
                            venta == null ? 0L : venta.getUnidadesVendidas(),
                            venta == null ? BigDecimal.ZERO : venta.getIngresosGenerados()
                    );
                })
                .sorted(Comparator.comparing(ProductoVentaResponse::unidadesVendidas)
                        .thenComparing(ProductoVentaResponse::productoNombre))
                .limit(limiteSeguro)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> productosBajoStock(Integer limite) {
        int valor = limite == null ? 5 : Math.max(0, limite);
        return productoRepository.findAllByStockLessThanEqualAndActivoTrueOrderByStockAsc(valor).stream()
                .map(RespuestaMapper::aProducto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResumenVentasResponse resumenVentas() {
        long completadas = ventaRepository.countByEstado(EstadoVenta.COMPLETADA);
        long anuladas = ventaRepository.countByEstado(EstadoVenta.ANULADA);
        BigDecimal ingresos = ventaRepository.sumarTotalPorEstado(EstadoVenta.COMPLETADA);
        return new ResumenVentasResponse(completadas, anuladas, ingresos == null ? BigDecimal.ZERO : ingresos);
    }
}
