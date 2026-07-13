package com.minimarket.config;

import com.minimarket.entity.*;
import com.minimarket.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Date;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository,
            ProductoRepository productoRepository,
            InventarioRepository inventarioRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            Rol admin = rolRepository.findByNombre("ADMIN").orElseGet(() -> rolRepository.save(new Rol("ADMIN")));
            Rol cliente = rolRepository.findByNombre("CLIENTE").orElseGet(() -> rolRepository.save(new Rol("CLIENTE")));

            usuarioRepository.findByUsername("admin").orElseGet(() -> {
                Usuario usuario = new Usuario();
                usuario.setUsername("admin");
                usuario.setPassword(passwordEncoder.encode("Admin123!"));
                usuario.setRoles(Set.of(admin));
                return usuarioRepository.save(usuario);
            });

            usuarioRepository.findByUsername("cliente1").orElseGet(() -> {
                Usuario usuario = new Usuario();
                usuario.setUsername("cliente1");
                usuario.setPassword(passwordEncoder.encode("Cliente123!"));
                usuario.setRoles(Set.of(cliente));
                return usuarioRepository.save(usuario);
            });

            Categoria bebidas = categoriaRepository.findAll().stream()
                    .filter(c -> "Bebidas".equalsIgnoreCase(c.getNombre()))
                    .findFirst()
                    .orElseGet(() -> {
                        Categoria categoria = new Categoria();
                        categoria.setNombre("Bebidas");
                        return categoriaRepository.save(categoria);
                    });

            if (productoRepository.findAll().isEmpty()) {
                Producto producto = new Producto();
                producto.setNombre("Agua mineral 1.5 L");
                producto.setPrecio(1290.0);
                producto.setStock(35);
                producto.setCategoria(bebidas);
                Producto guardado = productoRepository.save(producto);

                Inventario movimiento = new Inventario();
                movimiento.setProducto(guardado);
                movimiento.setCantidad(35);
                movimiento.setTipoMovimiento("ENTRADA");
                movimiento.setFechaMovimiento(new Date());
                inventarioRepository.save(movimiento);
            }
        };
    }
}
