package com.minimarket.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Minimarket Plus API",
                version = "1.0.0",
                description = "Documentación técnica de los endpoints REST del backend de Minimarket Plus. " +
                        "La versión inicial documenta en detalle los recursos Productos y Carrito.",
                contact = @Contact(name = "Equipo de Desarrollo Minimarket Plus"),
                license = @License(name = "Uso académico")
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Servidor local de desarrollo")
        }
)
@SecurityScheme(
        name = "basicAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "basic",
        description = "Autenticación HTTP Basic utilizada por los endpoints protegidos durante las pruebas locales."
)
public class OpenApiConfig {
}
