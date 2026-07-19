package com.minimarket.config;

import com.minimarket.entity.*;
import com.minimarket.entity.enums.RolNombre;
import com.minimarket.entity.enums.TipoMovimiento;
import com.minimarket.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DatosInicialesConfig {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner cargarDatosIniciales(@Value("${app.demo-data.enabled:true}") boolean habilitado) {
        return args -> {
            Rol admin = obtenerOCrearRol(RolNombre.ADMIN);
            Rol cajero = obtenerOCrearRol(RolNombre.CAJERO);
            Rol cliente = obtenerOCrearRol(RolNombre.CLIENTE);

            if (!habilitado) {
                return;
            }

            Usuario usuarioAdmin = obtenerOCrearUsuario(
                    "admin", "Administrador EFT", "admin@minimarket.cl", "Admin123!", Set.of(admin)
            );
            obtenerOCrearUsuario(
                    "cajero", "Cajero Demo", "cajero@minimarket.cl", "Cajero123!", Set.of(cajero)
            );
            obtenerOCrearUsuario(
                    "cliente", "Cliente Demo", "cliente@minimarket.cl", "Cliente123!", Set.of(cliente)
            );

            if (categoriaRepository.count() == 0 && productoRepository.count() == 0) {
                Categoria abarrotes = categoriaRepository.save(Categoria.builder()
                        .nombre("Abarrotes").descripcion("Productos no perecibles de consumo diario").activo(true).build());
                Categoria bebidas = categoriaRepository.save(Categoria.builder()
                        .nombre("Bebidas").descripcion("Bebidas sin alcohol y aguas").activo(true).build());
                Categoria limpieza = categoriaRepository.save(Categoria.builder()
                        .nombre("Limpieza").descripcion("Artículos para el cuidado del hogar").activo(true).build());

                crearProductoDemo("Arroz 1 kg", "Arroz grado 1", "1490", 30, 8, abarrotes, usuarioAdmin);
                crearProductoDemo("Agua mineral 1.5 L", "Agua sin gas", "1190", 25, 6, bebidas, usuarioAdmin);
                crearProductoDemo("Detergente 1 L", "Detergente líquido concentrado", "3990", 12, 5, limpieza, usuarioAdmin);
            }
        };
    }

    private Rol obtenerOCrearRol(RolNombre nombre) {
        return rolRepository.findByNombre(nombre)
                .orElseGet(() -> rolRepository.save(Rol.builder().nombre(nombre).build()));
    }

    private Usuario obtenerOCrearUsuario(
            String username,
            String nombre,
            String email,
            String password,
            Set<Rol> roles
    ) {
        return usuarioRepository.findByUsernameIgnoreCase(username)
                .orElseGet(() -> usuarioRepository.save(Usuario.builder()
                        .username(username)
                        .nombre(nombre)
                        .email(email)
                        .password(passwordEncoder.encode(password))
                        .activo(true)
                        .roles(new HashSet<>(roles))
                        .build()));
    }

    private void crearProductoDemo(
            String nombre,
            String descripcion,
            String precio,
            int stock,
            int stockMinimo,
            Categoria categoria,
            Usuario responsable
    ) {
        Producto producto = productoRepository.save(Producto.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .precio(new BigDecimal(precio))
                .porcentajeDescuento(BigDecimal.ZERO)
                .stock(stock)
                .stockMinimo(stockMinimo)
                .activo(true)
                .categoria(categoria)
                .build());

        inventarioRepository.save(Inventario.builder()
                .producto(producto)
                .cantidad(stock)
                .tipoMovimiento(TipoMovimiento.ENTRADA)
                .fechaMovimiento(LocalDateTime.now())
                .motivo("Carga inicial de demostración")
                .stockResultante(stock)
                .usuarioResponsable(responsable)
                .build());
    }
}
