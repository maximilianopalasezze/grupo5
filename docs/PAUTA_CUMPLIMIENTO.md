# Matriz de cumplimiento de la pauta EFT

| Criterio | Implementación incluida | Evidencia recomendada |
|---|---|---|
| 1. Microservicios/operaciones | Módulos REST de autenticación, usuarios, categorías, productos, inventario, órdenes de compra, carrito, ventas y reportes de productos más/menos vendidos; capas controller/service/repository/DTO/entity | Swagger, pruebas de CRUD, checkout, inventario y reportes |
| 2. Seguridad | JWT HS256, BCrypt, API stateless, roles ADMIN/CAJERO/CLIENTE, 401/403 JSON, validación de propiedad | Login, token, accesos permitidos/denegados, código SecurityConfig |
| 3. Pruebas unitarias | JUnit 5, Mockito, MockMvc, pruebas de inventario, productos, ventas, JWT y autorización; JaCoCo | `./mvnw clean test` y `target/site/jacoco/index.html` |
| 4. OpenAPI y HATEOAS | Swagger UI, OpenAPI JSON, esquema Bearer JWT, `@Operation`, `@Tag`, enlaces `_links` | `/swagger-ui.html`, `/v3/api-docs`, respuestas con `_links` |
| 5. Integración backend | Venta transaccional, descuento y reposición de stock, historial de movimientos, órdenes automáticas por stock mínimo, carrito y reportes | Flujo completo producto → carrito → venta → inventario → anulación |
| 6. Informe | README, decisiones técnicas, cronograma y guía de evidencias | Incorporar capturas reales en plantilla y exportar PDF |
| 7. Video | Guion ordenado para 7–10 minutos | Ejecución en vivo, seguridad, pruebas, documentación y conclusiones |
| 8. Calidad | DTOs, validaciones, BigDecimal, enums, constructor injection, excepciones globales, borrado lógico, repositorio limpio | Estructura de paquetes y revisión del código |

## Observación arquitectónica

El proyecto base entregado es una sola aplicación Spring Boot. Por ello, la solución se organizó como backend modular con dominios claramente separados. Esta decisión evita inventar infraestructura distribuida no solicitada por el código base y deja preparada una futura separación física en microservicios.
