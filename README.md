# Tienda de electrodomésticos

Aplicación web de una tienda de electrodomésticos hecha para el curso Desarrollo Web Integrado. Tiene una API REST con Spring Boot y una aplicación Angular que la consume.

## Estructura del repositorio

| Carpeta | Contenido |
|---|---|
| `ecommerce-electrodomesticos` | Backend: Java 17, Spring Boot, Spring Data JPA, MySQL y Spring Security con JWT |
| `ecommerce-frontend` | Front-end: Angular 19, TypeScript y SASS |

Cada carpeta tiene su propio README con el detalle técnico, los endpoints y las rutas.

## Funcionalidades

- Registro e inicio de sesión con JWT y dos roles: ADMIN y CLIENTE.
- Cliente: ver productos, crear y cancelar pedidos, ver su historial y editar su perfil.
- Administrador: CRUD de productos, gestión de clientes, pedidos realizados y reportes básicos.

## Cómo ejecutarlo en local

Los pasos completos están en `LEEME.txt`. En resumen: encender MySQL en XAMPP, ejecutar el backend (`EcommerceApplication`) y luego iniciar el front con `iniciar-frontend.bat` o `npm install` y `npm start` dentro de `ecommerce-frontend`.

Usuarios de prueba:

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | admin@correo.com | admin1234 |
| CLIENTE | juan@correo.com | 12345678 |

## Despliegue

El front se publica en Firebase Hosting, el backend en Render y la base de datos en TiDB Cloud Starter. Los pasos están en `GUIA_DESPLIEGUE.txt`.
