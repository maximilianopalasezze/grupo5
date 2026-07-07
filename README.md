# Minimarket Plus – Documentación con OpenAPI

Backend académico desarrollado con Spring Boot para la gestión de productos, carritos, categorías, inventario, ventas y usuarios.

Esta versión incorpora documentación técnica basada en OpenAPI 3 mediante `springdoc-openapi`, junto con Swagger UI para explorar y probar los endpoints REST de forma interactiva.

## Tecnologías utilizadas

- Java 17
- Spring Boot 3.4.1
- Spring Web
- Spring Data JPA
- Spring Security
- H2 Database
- springdoc-openapi 2.8.14
- Swagger UI
- Maven

## Ejecución local

### Requisitos previos

- Java 17 instalado y configurado.
- Postman opcional, para validar la especificación OpenAPI externamente.

### Windows PowerShell

Abre una terminal en la carpeta raíz del proyecto, donde se encuentran `pom.xml`, `src` y `mvnw.cmd`.

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

### Windows CMD

```bat
mvnw.cmd clean test
mvnw.cmd spring-boot:run
```

### Linux o macOS

```bash
./mvnw clean test
./mvnw spring-boot:run
```

La aplicación se inicia en:

```text
http://localhost:8080
```

## Documentación de la API

| Recurso | Dirección |
|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| Swagger UI alternativa | `http://localhost:8080/swagger-ui/index.html` |
| Documento OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| Consola H2 | `http://localhost:8080/h2-console` |

Los recursos **Productos** y **Carrito** fueron documentados en detalle mediante anotaciones OpenAPI, incluyendo:

- Operaciones CRUD.
- Descripciones funcionales.
- Parámetros de ruta.
- Ejemplos de cuerpos JSON.
- Respuestas exitosas.
- Respuestas de error `401` y `404`.
- Esquemas reutilizables para solicitudes, respuestas y errores.

Los demás controladores pueden aparecer en Swagger UI debido a la generación automática de Springdoc. La documentación manual detallada se enfocó en Productos y Carrito, según los requerimientos de la actividad.

## Autenticación para pruebas locales

Los endpoints de negocio utilizan autenticación HTTP Basic.

Para realizar pruebas desde Swagger UI o Postman, utiliza:

```text
Usuario: swaggeradmin
Contraseña: Swagger123!
```

En Swagger UI:

1. Ingresa a `http://localhost:8080/swagger-ui.html`.
2. Presiona el botón **Authorize**.
3. Selecciona `basicAuth`.
4. Ingresa las credenciales indicadas.
5. Ejecuta los endpoints disponibles.

> Estas credenciales fueron incorporadas únicamente para pruebas académicas locales y no representan una configuración válida para un ambiente productivo.

## Flujo sugerido de validación

1. Ejecutar `GET /api/categorias/1` para confirmar la categoría inicial disponible.
2. Ejecutar `GET /api/usuarios/1` para verificar el usuario de pruebas.
3. Crear un producto mediante `POST /api/productos`.
4. Crear un ítem de carrito mediante `POST /api/carrito`.
5. Consultar los ítems creados mediante `GET /api/carrito`.
6. Validar una respuesta de error utilizando un identificador inexistente, por ejemplo `GET /api/productos/999`.

Ejemplo para crear un producto:

```json
{
  "nombre": "Agua mineral 1.5 L",
  "precio": 1290,
  "stock": 35,
  "categoriaId": 1
}
```

Ejemplo para agregar un producto al carrito:

```json
{
  "usuarioId": 1,
  "productoId": 1,
  "cantidad": 2
}
```

> El valor de `productoId` debe reemplazarse por el identificador real devuelto al crear el producto.

## Exportación OpenAPI e importación en Postman

Con la aplicación en ejecución, la especificación OpenAPI se encuentra disponible en:

```text
http://localhost:8080/v3/api-docs
```

El archivo JSON exportado se incluye en el proyecto en:

```text
docs/openapi-minimarket-plus.json
```

Para importarlo en Postman:

1. Abrir Postman.
2. Seleccionar **Import**.
3. Importar el archivo `docs/openapi-minimarket-plus.json` o usar la URL `http://localhost:8080/v3/api-docs`.
4. Seleccionar la opción para crear una especificación OpenAPI y una colección de Postman.
5. Configurar Basic Auth con las credenciales de prueba.
6. Ejecutar `GET /api/carrito`.
7. Confirmar una respuesta `200 OK`.

## Pruebas automatizadas

### Windows PowerShell

```powershell
.\mvnw.cmd test
```

### Windows CMD

```bat
mvnw.cmd test
```

### Linux o macOS

```bash
./mvnw test
```

## Evidencias de la actividad

Las evidencias generadas para esta actividad incluyen:

- Swagger UI con endpoints de Producto y Carrito documentados.
- Autorización HTTP Basic desde Swagger UI.
- Creación exitosa de un producto con `201 Created`.
- Creación y actualización de un ítem de carrito.
- Consulta individual y listado de ítems de carrito con `200 OK`.
- Validación de respuesta `404 Not Found`.
- Exportación del archivo JSON desde `/v3/api-docs`.
- Importación de la especificación OpenAPI en Postman.
- Prueba externa exitosa desde Postman.
