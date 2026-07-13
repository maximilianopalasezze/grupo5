# Minimarket Plus - Semana 8 OpenAPI + HATEOAS

Backend academico desarrollado con Spring Boot para gestionar productos, carrito de compra, inventario y usuarios.

Esta version implementa documentacion avanzada con OpenAPI y enlaces HATEOAS en los endpoints principales solicitados en la actividad de Semana 8.

## Tecnologias

- Java 17
- Spring Boot 3.4.1
- Spring Web
- Spring Data JPA
- Spring Security
- Spring HATEOAS
- springdoc-openapi 2.8.14
- H2 Database
- Maven Wrapper

## Ejecucion local

En Windows PowerShell, abrir una terminal en la raiz del proyecto y ejecutar:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

En Linux o macOS:

```bash
chmod +x mvnw
./mvnw clean test
./mvnw spring-boot:run
```

La aplicacion queda disponible en:

```text
http://localhost:8080
```

## Swagger UI y OpenAPI

| Recurso | URL |
|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| H2 Console | `http://localhost:8080/h2-console` |

## Autenticacion de prueba

Los endpoints de negocio requieren HTTP Basic.

```text
Usuario: admin
Contrasena: Admin123!
```

El usuario y los datos iniciales se crean automaticamente mediante `DataInitializer`.

## Endpoints principales documentados

### Productos

- `GET /api/productos`
- `GET /api/productos/{id}`
- `POST /api/productos`
- `PUT /api/productos/{id}`
- `DELETE /api/productos/{id}`

### Carrito

- `GET /api/carrito`
- `GET /api/carrito/{id}`
- `POST /api/carrito`
- `PUT /api/carrito/{id}`
- `DELETE /api/carrito/{id}`

### Inventario

- `GET /api/inventario`
- `GET /api/inventario/{id}`
- `POST /api/inventario`
- `PUT /api/inventario/{id}`
- `DELETE /api/inventario/{id}`

### Usuarios

- `GET /api/usuarios`
- `GET /api/usuarios/{id}`
- `POST /api/usuarios`
- `PUT /api/usuarios/{id}`
- `DELETE /api/usuarios/{id}`

## HATEOAS

Las respuestas de los endpoints principales retornan `EntityModel` o `CollectionModel`, incorporando enlaces dinamicos como:

- `self`
- `productos`
- `carrito`
- `inventario`
- `usuarios`
- `producto`
- `usuario`
- `categoria`

Ejemplo resumido de una respuesta HATEOAS:

```json
{
  "id": 1,
  "nombre": "Agua mineral 1.5 L",
  "precio": 1290,
  "stock": 35,
  "categoria": {
    "id": 1,
    "nombre": "Bebidas"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/productos/1"
    },
    "productos": {
      "href": "http://localhost:8080/api/productos"
    }
  }
}
```

## Exportacion para Postman

Con la aplicacion ejecutandose, exportar el contrato OpenAPI con:

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/v3/api-docs" -OutFile ".\docs\openapi-minimarket-plus-s8.json"
```

Luego importar el archivo JSON en Postman y validar los endpoints con Basic Auth.

## Limpieza antes de entregar

Antes de subir a GitHub revisar:

```powershell
git status
```

No se debe subir `target/`, `.idea/` ni archivos generados innecesarios.
