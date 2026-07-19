package com.minimarket.repository;

import com.minimarket.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findAllByActivoTrueOrderByNombreAsc();
    List<Producto> findAllByStockLessThanEqualAndActivoTrueOrderByStockAsc(Integer stock);
    boolean existsByCategoriaId(Long categoriaId);
}
