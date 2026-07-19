package com.minimarket.repository;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.enums.EstadoVenta;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    @Query("""
            select d.producto.id as productoId,
                   d.producto.nombre as productoNombre,
                   sum(d.cantidad) as unidadesVendidas,
                   sum(d.subtotal) as ingresosGenerados
            from DetalleVenta d
            where d.venta.estado = :estado
            group by d.producto.id, d.producto.nombre
            order by sum(d.cantidad) desc
            """)
    List<ProductoVentaProjection> obtenerProductosMasVendidos(
            @Param("estado") EstadoVenta estado,
            Pageable pageable
    );
}
