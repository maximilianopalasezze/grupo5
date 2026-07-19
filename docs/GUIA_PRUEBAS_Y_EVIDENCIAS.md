# Guía de pruebas y capturas para el informe

## 1. Ejecución del proyecto

Capturar:

1. Consola con aplicación iniciada sin errores.
2. Swagger UI cargado.
3. OpenAPI JSON en `/v3/api-docs`.
4. Base H2 con tablas creadas, si se desea complementar.

## 2. Seguridad

Realizar y capturar:

1. Login ADMIN exitoso y token JWT.
2. Login con contraseña incorrecta: respuesta 401.
3. Acceso a `/api/inventario` sin token: 401.
4. Acceso de CLIENTE a `/api/usuarios`: 403.
5. Acceso de ADMIN a `/api/usuarios`: 200.
6. Evidencia del hash BCrypt en base de datos, sin revelar contraseñas reales.
7. Código de `SecurityConfig`, `JwtService`, roles y `@JsonProperty(WRITE_ONLY)`.

## 3. Productos y categorías

1. Crear categoría como ADMIN.
2. Crear producto con stock inicial.
3. Consultar producto y mostrar `_links` HATEOAS.
4. Actualizar precio/promoción.
5. Filtrar productos disponibles.

## 4. Inventario

1. Registrar `ENTRADA` y demostrar aumento de stock.
2. Registrar `SALIDA` y demostrar disminución.
3. Intentar una salida superior al stock y mostrar error 400.
4. Mostrar historial del producto y `stockResultante`.
5. Dejar un producto bajo su mínimo y mostrar la orden de compra automática.

## 5. Carrito y venta

1. Iniciar sesión como CLIENTE.
2. Agregar dos productos al carrito.
3. Mostrar cálculo de subtotales y total.
4. Ejecutar `/api/ventas/checkout`.
5. Consultar `/api/ventas/mias`.
6. Mostrar que el stock disminuyó y que apareció un movimiento `VENTA`.
7. Como ADMIN, anular la venta y mostrar reposición de stock.

## 6. Reportes

1. Productos más vendidos.
2. Productos menos vendidos, incluyendo los que todavía no registran ventas.
3. Productos bajo stock.
4. Resumen de ventas e ingresos.

## 7. Pruebas automatizadas

Ejecutar:

```bash
./mvnw clean test
```

Capturar:

1. Resultado `BUILD SUCCESS`.
2. Cantidad de pruebas ejecutadas y cero fallos.
3. Reporte `target/site/jacoco/index.html`.
4. Una prueba de servicio con Mockito.
5. Una prueba de integración con MockMvc/JWT.

## 8. Mejoras que deben explicarse

- Migración de `formLogin` a JWT.
- Implementación de clases JWT antes vacías.
- DTOs para no exponer entidades ni contraseñas.
- `BigDecimal` en precios.
- Validaciones y manejo global de errores.
- Trazabilidad de inventario.
- Transacciones de venta.
- Roles y restricciones.
- OpenAPI y HATEOAS.
- Limpieza de `.idea` y `target`.
