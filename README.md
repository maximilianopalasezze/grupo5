# MiniMarket Plus – EFT Desarrollo Backend II

Backend REST desarrollado con **Spring Boot 3**, Java 17, Spring Security, JWT, JPA/Hibernate, H2, OpenAPI y HATEOAS.

La solución integra los módulos de autenticación, usuarios, categorías, productos, inventario, órdenes de compra, carrito, ventas y reportes. Las operaciones de venta se ejecutan de forma transaccional: validan disponibilidad, calculan descuentos y totales, descuentan stock, registran movimientos de inventario y guardan el detalle de la venta.

## Requisitos

- Java 17 o superior.
- Conexión a internet durante la primera compilación para descargar dependencias Maven.
- Puerto 8080 disponible, o definir `SERVER_PORT`.

## Ejecución

En Windows:

```powershell
mvnw.cmd clean test
mvnw.cmd spring-boot:run
```

En Linux/macOS:

```bash
./mvnw clean test
./mvnw spring-boot:run
```

Luego abrir:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- API HATEOAS: `http://localhost:8080/api`

Datos de conexión H2 para IntelliJ/DataGrip u otro cliente local:

- JDBC URL: `jdbc:h2:file:./data/minimarketdb`
- Usuario: `sa`
- Contraseña: `minimarket`

La consola web H2 queda deshabilitada por defecto. Para una demostración estrictamente local puede activarse con `H2_CONSOLE_ENABLED=true`; no debe habilitarse en un despliegue público.

## Usuarios de demostración

| Rol | Usuario | Contraseña |
|---|---|---|
| ADMIN | `admin` | `Admin123!` |
| CAJERO | `cajero` | `Cajero123!` |
| CLIENTE | `cliente` | `Cliente123!` |

Estas credenciales solo facilitan la demostración académica. Para desactivar la carga inicial, usar `DEMO_DATA_ENABLED=false`.

## Seguridad implementada

- Contraseñas cifradas con BCrypt.
- Contraseña excluida de respuestas mediante DTOs y `@JsonProperty(WRITE_ONLY)`.
- JWT firmado con HS256 y expiración configurable.
- API sin estado: `SessionCreationPolicy.STATELESS`.
- Autorización mediante roles `ADMIN`, `CAJERO` y `CLIENTE`.
- Respuestas JSON para errores 401 y 403.
- Validación de propiedad: un cliente solo consulta sus propias ventas y su propio carrito.
- Borrado lógico de usuarios y productos para conservar trazabilidad.

Variables recomendadas:

```text
JWT_SECRET=<clave Base64 de al menos 32 bytes>
JWT_EXPIRATION_SECONDS=3600
DB_URL=jdbc:h2:file:./data/minimarketdb;AUTO_SERVER=TRUE;DB_CLOSE_ON_EXIT=FALSE
DB_USERNAME=sa
DB_PASSWORD=minimarket
H2_CONSOLE_ENABLED=false
DDL_AUTO=update
DEMO_DATA_ENABLED=true
```

## Matriz de autorización

| Recurso | ADMIN | CAJERO | CLIENTE | Público |
|---|---:|---:|---:|---:|
| Login y registro | Sí | Sí | Sí | Sí |
| Consultar productos/categorías | Sí | Sí | Sí | Sí |
| Crear/editar productos y categorías | Sí | No | No | No |
| Movimientos de inventario | Sí | Sí | No | No |
| Consultar órdenes de compra | Sí | Sí | No | No |
| Cambiar estado de orden de compra | Sí | No | No | No |
| Gestión de usuarios y roles | Sí | No | No | No |
| Carrito | No | No | Sí | No |
| Crear venta | Sí | Sí | Sí | No |
| Listar todas las ventas | Sí | Sí | No | No |
| Anular venta | Sí | No | No | No |
| Reportes | Sí | No | No | No |

## Reglas de negocio principales

1. El stock no puede quedar negativo.
2. El stock se cambia por el módulo de inventario, no al editar un producto.
3. `ENTRADA` suma stock, `SALIDA` descuenta y `AJUSTE` fija el stock final.
4. Los movimientos `VENTA` y `ANULACION_VENTA` solo se generan automáticamente.
5. Cuando el stock queda igual o inferior al mínimo, se genera una orden de compra pendiente sin duplicar otra pendiente del mismo producto.
6. Una venta rechaza productos no disponibles y falla completa si cualquier ítem no tiene stock.
7. Una venta registra precio unitario y subtotal históricos.
8. Anular una venta repone el stock y deja evidencia en inventario.
9. El despacho a domicilio exige dirección.
10. El carrito impide superar el stock disponible.
11. Las promociones se gestionan mediante porcentaje de descuento en el producto.

## Endpoints principales

### Autenticación

- `POST /api/auth/registro`
- `POST /api/auth/login`

### Productos y categorías

- `GET /api/productos`
- `GET /api/productos/{id}`
- `POST /api/productos`
- `PUT /api/productos/{id}`
- `DELETE /api/productos/{id}`
- `GET /api/categorias`
- `POST /api/categorias`

### Inventario

- `GET /api/inventario`
- `POST /api/inventario/movimientos`

### Órdenes de compra

- `GET /api/ordenes-compra`
- `GET /api/ordenes-compra/{id}`
- `PUT /api/ordenes-compra/{id}/estado`

### Carrito y ventas

- `GET /api/carrito`
- `POST /api/carrito/items`
- `PUT /api/carrito/items/{itemId}`
- `DELETE /api/carrito/items/{itemId}`
- `POST /api/ventas`
- `POST /api/ventas/checkout`
- `GET /api/ventas/mias`
- `PUT /api/ventas/{id}/anular`

### Reportes

- `GET /api/reportes/productos-mas-vendidos`
- `GET /api/reportes/productos-menos-vendidos`
- `GET /api/reportes/bajo-stock`
- `GET /api/reportes/resumen-ventas`

## Ejemplo de login

```json
{
  "username": "admin",
  "password": "Admin123!"
}
```

Copiar el valor de `token` y usar:

```text
Authorization: Bearer <token>
```

En Swagger, presionar **Authorize** y pegar solamente el token.

## Pruebas automatizadas

Ejecutar:

```bash
./mvnw clean test
```

Se incluyen pruebas de:

- Login correcto e incorrecto.
- Acceso público a productos.
- Respuestas 401 y 403.
- Autorización de ADMIN y CLIENTE.
- Registro de clientes.
- Publicación de OpenAPI.
- Entradas, salidas y restricciones de inventario.
- Generación automática de órdenes de compra por bajo stock.
- Registro del stock inicial.
- Cálculo de ventas y descuento de stock.

El reporte JaCoCo queda en:

```text
target/site/jacoco/index.html
```

## Estructura

```text
src/main/java/com/minimarket
├── config       # Seguridad, OpenAPI y datos iniciales
├── controller   # API REST y enlaces HATEOAS
├── dto          # Contratos de entrada/salida
├── entity       # Modelo JPA y enumeraciones
├── exception    # Excepciones y manejo global
├── mapper       # Conversión segura entidad → DTO
├── repository   # Persistencia y consultas de reportes
├── security     # UserDetails, JWT y errores 401/403
└── service      # Reglas de negocio y transacciones
```

## Documentación adicional

- `docs/GUIA_PRUEBAS_Y_EVIDENCIAS.md`
- `docs/GUION_VIDEO_7_10_MIN.md`
- `docs/CRONOGRAMA.md`
- `docs/DECISIONES_TECNICAS.md`
- `docs/PAUTA_CUMPLIMIENTO.md`
- `MiniMarket_Plus_EFT.postman_collection.json`
