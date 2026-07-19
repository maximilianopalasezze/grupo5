package com.minimarket.service;

import com.minimarket.dto.auth.AuthResponse;
import com.minimarket.dto.auth.LoginRequest;
import com.minimarket.dto.auth.RegistroRequest;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.enums.RolNombre;
import com.minimarket.exception.RecursoDuplicadoException;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.mapper.RespuestaMapper;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        validarDisponibilidad(request.username(), request.email());
        Rol rolCliente = rolRepository.findByNombre(RolNombre.CLIENTE)
                .orElseThrow(() -> new RecursoNoEncontradoException("El rol CLIENTE no se encuentra configurado"));

        Usuario usuario = Usuario.builder()
                .username(request.username().trim())
                .nombre(request.nombre().trim())
                .email(request.email().trim().toLowerCase())
                .password(passwordEncoder.encode(request.password()))
                .activo(true)
                .roles(new HashSet<>(Set.of(rolCliente)))
                .build();

        Usuario guardado = usuarioRepository.save(usuario);
        return crearRespuesta(guardado);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        Usuario usuario = usuarioRepository.findByUsernameIgnoreCase(request.username())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        return crearRespuesta(usuario);
    }

    private AuthResponse crearRespuesta(Usuario usuario) {
        return new AuthResponse(
                jwtService.generarToken(usuario),
                "Bearer",
                jwtService.getExpiracionSegundos(),
                RespuestaMapper.aUsuario(usuario)
        );
    }

    private void validarDisponibilidad(String username, String email) {
        if (usuarioRepository.existsByUsernameIgnoreCase(username.trim())) {
            throw new RecursoDuplicadoException("El nombre de usuario ya está registrado");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(email.trim())) {
            throw new RecursoDuplicadoException("El correo electrónico ya está registrado");
        }
    }
}
