package com.minimarket.dto.usuario;

import java.util.Set;

public record UsuarioResponse(
        Long id,
        String username,
        String nombre,
        String email,
        Boolean activo,
        Set<String> roles
) {}
