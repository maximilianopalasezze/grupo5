package com.minimarket;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OpenApiHateoasTests {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void apiDocsShouldExposeRequiredEndpointsAndSecurityScheme() {
        ResponseEntity<String> response = restTemplate.getForEntity("/v3/api-docs", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        String body = response.getBody();
        assertNotNull(body);
        assertTrue(body.contains("/api/productos"));
        assertTrue(body.contains("/api/carrito"));
        assertTrue(body.contains("/api/inventario"));
        assertTrue(body.contains("/api/usuarios"));
        assertTrue(body.contains("basicAuth"));
    }

    @Test
    void productosEndpointShouldReturnHateoasLinksWithBasicAuth() {
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("admin", "Admin123!")
                .getForEntity("/api/productos", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        String body = response.getBody();
        assertNotNull(body);
        assertTrue(body.contains("_links"));
        assertTrue(body.contains("self"));
        assertTrue(body.contains("productos"));
    }

    @Test
    void carritoEndpointShouldBeProtectedWithoutCredentials() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/carrito", String.class);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
}
