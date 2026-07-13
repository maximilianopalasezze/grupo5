package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Set;

@Schema(description = "Datos para crear o actualizar un usuario")
public class UsuarioRequest {
    @Schema(description = "Nombre de usuario", example = "cliente1", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(description = "Contrasena del usuario. Solo se recibe en solicitudes y no se expone en respuestas", example = "Cliente123!", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @Schema(description = "Identificadores de roles asociados", example = "[2]")
    private Set<Long> roleIds;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Set<Long> getRoleIds() { return roleIds; }
    public void setRoleIds(Set<Long> roleIds) { this.roleIds = roleIds; }
}
