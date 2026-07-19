package com.minimarket.dto.auth;

import com.minimarket.dto.usuario.UsuarioResponse;

public record AuthResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        UsuarioResponse usuario
) {}
