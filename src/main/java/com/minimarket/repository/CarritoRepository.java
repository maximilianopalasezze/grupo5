package com.minimarket.repository;

import com.minimarket.entity.Carrito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CarritoRepository extends JpaRepository<Carrito, Long> {
    List<Carrito> findByUsuarioUsernameIgnoreCaseOrderByIdAsc(String username);
    Optional<Carrito> findByUsuarioUsernameIgnoreCaseAndProductoId(String username, Long productoId);
    Optional<Carrito> findByIdAndUsuarioUsernameIgnoreCase(Long id, String username);
    void deleteByUsuarioUsernameIgnoreCase(String username);
}
