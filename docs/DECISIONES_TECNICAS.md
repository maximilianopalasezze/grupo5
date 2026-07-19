# Decisiones técnicas y mejoras aplicadas

## Arquitectura

Se mantuvo una aplicación Spring Boot modular porque el proyecto base entregado corresponde a una sola unidad desplegable. Dentro de ella, cada dominio está separado mediante controlador, servicio, repositorio, DTO y entidad. Esta organización permite migrar posteriormente los módulos a microservicios independientes sin mezclar reglas de negocio.

## Seguridad

Se reemplazó el inicio de sesión con formulario por una API sin estado basada en JWT. Las contraseñas se almacenan con BCrypt, nunca se incluyen en DTOs de respuesta y además el atributo de entidad está marcado como solo escritura. Los roles se guardan en base de datos y se transforman en autoridades `ROLE_ADMIN`, `ROLE_CAJERO` y `ROLE_CLIENTE`.

## Protección de datos

Las entidades no se exponen directamente. Los DTOs entregan únicamente campos necesarios. El cliente opera sobre su identidad obtenida desde el token, evitando que pueda indicar el usuario de otro carrito o consultar ventas ajenas.

## Inventario y ventas

El cambio de stock se centraliza en `InventarioService`. Si el stock queda igual o inferior al mínimo, `OrdenCompraService` genera automáticamente una orden pendiente y evita duplicados. Las ventas usan `@Transactional`, por lo que una falla en cualquier producto revierte la operación completa. Se guarda el precio utilizado en cada detalle para conservar el historial incluso si el precio del producto cambia posteriormente.

## Persistencia

Se usa H2 en archivo para facilitar ejecución y demostración. La URL se configura por variable de entorno, por lo que el proyecto puede migrar a otra base de datos modificando configuración y dependencia del driver.

## Documentación

OpenAPI describe contratos y seguridad. HATEOAS agrega enlaces de navegación a productos, categorías, usuarios, carrito, ventas, inventario y reportes.

## Calidad

- Inyección por constructor.
- DTOs con Bean Validation.
- `BigDecimal` para dinero.
- Enumeraciones para estados y tipos.
- Excepciones de negocio centralizadas.
- Borrado lógico donde existe historial.
- Repositorio limpio de `target` e `.idea`.
- Pruebas unitarias e integración.
- JaCoCo para evidenciar cobertura.
