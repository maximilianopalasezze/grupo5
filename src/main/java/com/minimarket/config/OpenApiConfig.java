package com.minimarket.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI minimarketOpenApi() {
        SecurityScheme basicAuth = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("basic")
                .description("Autenticacion HTTP Basic para endpoints protegidos del backend Minimarket Plus.");

        return new OpenAPI()
                .info(new Info()
                        .title("Minimarket Plus API")
                        .version("2.0.0")
                        .description("Documentacion avanzada OAS con enlaces HATEOAS para productos, carrito, inventario y usuarios.")
                        .contact(new Contact().name("Equipo Desarrollo Backend II")))
                .servers(List.of(new Server().url("http://localhost:8080").description("Servidor local de desarrollo")))
                .schemaRequirement("basicAuth", basicAuth)
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"));
    }
}
