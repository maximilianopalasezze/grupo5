package com.minimarket.dto.usuario;

import com.minimarket.entity.enums.RolNombre;
import jakarta.validation.constraints.*;

import java.util.Set;

public record UsuarioCreateRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(min = 4, max = 50) String username,
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100) String nombre,
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido") String email,
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 72)
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
                message = "La contraseña debe incluir mayúscula, minúscula y número") String password,
        @NotEmpty(message = "Debe asignar al menos un rol") Set<RolNombre> roles,
        Boolean activo
) {}
