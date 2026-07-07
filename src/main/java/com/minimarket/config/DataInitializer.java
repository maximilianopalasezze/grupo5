package com.minimarket.config;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedDevelopmentData(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository,
            ProductoRepository productoRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            Rol adminRole = rolRepository.findByNombre("ROLE_ADMIN")
                    .orElseGet(() -> {
                        Rol rol = new Rol();
                        rol.setNombre("ROLE_ADMIN");
                        return rolRepository.save(rol);
                    });

            if (usuarioRepository.findByUsername("swaggeradmin").isEmpty()) {
                Usuario usuario = new Usuario();
                usuario.setUsername("swaggeradmin");
                usuario.setPassword(passwordEncoder.encode("Swagger123!"));
                usuario.setRoles(Set.of(adminRole));
                usuarioRepository.save(usuario);
            }

            Categoria bebidas = categoriaRepository.findByNombre("Bebidas")
                    .orElseGet(() -> {
                        Categoria categoria = new Categoria();
                        categoria.setNombre("Bebidas");
                        return categoriaRepository.save(categoria);
                    });

            if (productoRepository.count() == 0) {
                Producto producto = new Producto();
                producto.setNombre("Agua mineral 1.5 L");
                producto.setPrecio(1290.0);
                producto.setStock(35);
                producto.setCategoria(bebidas);
                productoRepository.save(producto);
            }
        };
    }
}
