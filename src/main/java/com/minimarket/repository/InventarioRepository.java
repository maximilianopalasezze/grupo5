package com.minimarket.repository;

import com.minimarket.entity.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventarioRepository extends JpaRepository<Inventario, Long> {
    List<Inventario> findAllByOrderByFechaMovimientoDesc();
    List<Inventario> findByProductoIdOrderByFechaMovimientoDesc(Long productoId);
}
