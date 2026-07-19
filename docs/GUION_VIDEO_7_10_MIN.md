# Guion sugerido para video de 7 a 10 minutos

## 0:00–0:45 — Presentación

- Nombre del proyecto y objetivo.
- Integrantes, responsabilidades y cronograma.
- Tecnologías utilizadas.

## 0:45–1:45 — Arquitectura y mejoras

- Mostrar estructura de paquetes.
- Explicar separación entre controller, service, repository, DTO y entity.
- Resumir mejoras respecto del código base.

## 1:45–3:00 — Seguridad

- Mostrar `SecurityConfig` y roles.
- Ejecutar login ADMIN.
- Autorizar Swagger con JWT.
- Demostrar un 401 sin token y un 403 con CLIENTE en endpoint ADMIN.

## 3:00–5:30 — Funcionamiento integrado

- Crear/consultar producto.
- Registrar movimiento de inventario.
- Entrar como CLIENTE, agregar producto al carrito y finalizar compra.
- Mostrar venta, descuento de stock y movimiento automático.
- Mostrar la orden de compra generada si el producto queda bajo stock mínimo.
- Anular venta como ADMIN y mostrar reposición.

## 5:30–6:20 — OpenAPI y HATEOAS

- Mostrar Swagger UI y `/v3/api-docs`.
- Abrir una respuesta con `_links` y explicar navegación.

## 6:20–7:30 — Pruebas

- Ejecutar `./mvnw clean test`.
- Mostrar pruebas exitosas.
- Mostrar JaCoCo y explicar casos críticos validados.

## 7:30–9:00 — Reportes y conclusiones

- Mostrar productos más vendidos, menos vendidos, bajo stock y resumen de ventas.
- Explicar aprendizajes, dificultades y posibles mejoras futuras.
- Confirmar repositorio público y documentación.

No leer código completo. Mostrar solo fragmentos relevantes y ejecutar las operaciones en vivo.
