package com.minimarket.repository;

import com.minimarket.entity.Venta;
import com.minimarket.entity.enums.EstadoVenta;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    @EntityGraph(attributePaths = {"usuario", "detalles", "detalles.producto"})
    List<Venta> findAllByOrderByFechaDesc();

    @EntityGraph(attributePaths = {"usuario", "detalles", "detalles.producto"})
    List<Venta> findByUsuarioUsernameIgnoreCaseOrderByFechaDesc(String username);

    @Override
    @EntityGraph(attributePaths = {"usuario", "detalles", "detalles.producto"})
    Optional<Venta> findById(Long id);

    long countByEstado(EstadoVenta estado);

    @Query("select coalesce(sum(v.total), 0) from Venta v where v.estado = :estado")
    BigDecimal sumarTotalPorEstado(@Param("estado") EstadoVenta estado);
}
