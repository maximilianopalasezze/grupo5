package com.minimarket.service;

import com.minimarket.dto.usuario.*;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.enums.RolNombre;
import com.minimarket.exception.RecursoDuplicadoException;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.exception.ReglaNegocioException;
import com.minimarket.mapper.RespuestaMapper;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(RespuestaMapper::aUsuario).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return RespuestaMapper.aUsuario(buscarEntidad(id));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorUsername(String username) {
        return RespuestaMapper.aUsuario(buscarPorUsername(username));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioCreateRequest request) {
        if (usuarioRepository.existsByUsernameIgnoreCase(request.username().trim())) {
            throw new RecursoDuplicadoException("El nombre de usuario ya está registrado");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new RecursoDuplicadoException("El correo electrónico ya está registrado");
        }

        Usuario usuario = Usuario.builder()
                .username(request.username().trim())
                .nombre(request.nombre().trim())
                .email(request.email().trim().toLowerCase())
                .password(passwordEncoder.encode(request.password()))
                .roles(obtenerRoles(request.roles()))
                .activo(request.activo() == null || request.activo())
                .build();
        return RespuestaMapper.aUsuario(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest request) {
        Usuario usuario = buscarEntidad(id);
        if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(request.email().trim(), id)) {
            throw new RecursoDuplicadoException("El correo electrónico ya pertenece a otro usuario");
        }
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(request.email().trim().toLowerCase());
        usuario.setRoles(obtenerRoles(request.roles()));
        if (request.activo() != null) {
            usuario.setActivo(request.activo());
        }
        return RespuestaMapper.aUsuario(usuario);
    }

    @Transactional
    public void desactivar(Long id, String usuarioActual) {
        Usuario usuario = buscarEntidad(id);
        if (usuario.getUsername().equalsIgnoreCase(usuarioActual)) {
            throw new ReglaNegocioException("No puedes desactivar tu propia cuenta administrativa");
        }
        usuario.setActivo(false);
    }

    @Transactional
    public void cambiarPassword(String username, CambioPasswordRequest request) {
        Usuario usuario = buscarPorUsername(username);
        if (!passwordEncoder.matches(request.passwordActual(), usuario.getPassword())) {
            throw new ReglaNegocioException("La contraseña actual no es correcta");
        }
        if (passwordEncoder.matches(request.nuevaPassword(), usuario.getPassword())) {
            throw new ReglaNegocioException("La nueva contraseña debe ser diferente a la actual");
        }
        usuario.setPassword(passwordEncoder.encode(request.nuevaPassword()));
    }

    public Usuario buscarEntidad(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con id " + id));
    }

    public Usuario buscarPorUsername(String username) {
        return usuarioRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + username));
    }

    private Set<Rol> obtenerRoles(Set<RolNombre> nombres) {
        return nombres.stream()
                .map(nombre -> rolRepository.findByNombre(nombre)
                        .orElseThrow(() -> new RecursoNoEncontradoException("Rol no configurado: " + nombre)))
                .collect(Collectors.toCollection(HashSet::new));
    }
}
