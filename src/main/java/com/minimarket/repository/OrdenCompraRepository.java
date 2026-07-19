package com.minimarket.repository;

import com.minimarket.entity.OrdenCompra;
import com.minimarket.entity.enums.EstadoOrdenCompra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrdenCompraRepository extends JpaRepository<OrdenCompra, Long> {
    List<OrdenCompra> findAllByOrderByFechaGeneracionDesc();
    Optional<OrdenCompra> findFirstByProductoIdAndEstadoOrderByFechaGeneracionDesc(
            Long productoId,
            EstadoOrdenCompra estado
    );
}
