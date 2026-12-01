# Ecommerce Electrodomésticos — Front-end Angular (Avance 3)

Aplicación Angular que consume la API REST de Spring Boot del proyecto. Permite a los clientes ver productos, hacer pedidos y editar su perfil, y al administrador gestionar productos, clientes y pedidos.

## Tecnologías

- Angular 19 (componentes standalone) y TypeScript
- SASS (SCSS) con variables y mixins, diseño responsive con grid y flex
- Formularios reactivos y HttpClient con interceptors

## Requisitos

- Node.js 18.19 o superior (recomendado 20 o 22)
- El backend de Spring Boot corriendo en `http://localhost:8080` con MySQL encendido en XAMPP

## Cómo ejecutarlo

```
npm install
npm start
```

La aplicación queda en `http://localhost:4200`.

La URL de la API se configura en `src/environments/environment.development.ts` (`apiUrl`). Para el despliegue se completa `src/environments/environment.ts`.

## Usuarios de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | admin@correo.com | admin1234 |
| CLIENTE | juan@correo.com | 12345678 |

## Rutas

| Ruta | Acceso | Pantalla |
|---|---|---|
| `/login`, `/registro` | Sin sesión | Inicio de sesión y registro |
| `/productos` | CLIENTE | Catálogo con búsqueda |
| `/pedidos/nuevo` | CLIENTE | Crear un pedido |
| `/pedidos` | CLIENTE | Historial y cancelación |
| `/perfil` | CLIENTE | Editar perfil |
| `/admin/productos` | ADMIN | Lista de productos |
| `/admin/productos/nuevo`, `/admin/productos/:id/editar` | ADMIN | Crear y editar producto |
| `/admin/clientes` | ADMIN | Clientes y estado de la cuenta |
| `/admin/pedidos` | ADMIN | Todos los pedidos con filtro por estado |
| `/admin/reportes` | ADMIN | Resumen general, productos más vendidos y stock bajo |

Las rutas están protegidas con guards: sin sesión redirigen a `/login` y con un rol distinto redirigen a la pantalla de inicio del usuario.

## Estructura

```
src/app
 ├─ core/        modelos, servicios HTTP, guards, interceptors y utilidades
 ├─ shared/      navbar, notificaciones y mensajes de validación
 ├─ features/
 │   ├─ auth/        login y registro
 │   ├─ productos/   catálogo, gestión y formulario de producto
 │   ├─ pedidos/     nuevo pedido, mis pedidos y pedidos (admin)
 │   ├─ clientes/    perfil y gestión de clientes (admin)
 │   └─ reportes/    panel de reportes (admin)
 └─ environments/    configuración de la URL de la API
src/styles          variables y mixins de SASS
```

## Integración con el backend

- **Autenticación:** JWT. Al iniciar sesión se llama a `POST /api/auth/login`; el backend responde con el token y los datos del usuario (incluido el rol). La sesión se guarda en `sessionStorage` junto con la fecha de vencimiento del token. Un interceptor agrega el header `Authorization: Bearer <token>` a cada petición hacia la API, y los guards usan el rol para proteger las rutas.
- **Errores:** un segundo interceptor muestra el mensaje que envía el backend (`mensaje`) o uno genérico según el código (sin conexión, 401, 403, 404, 500). Si el servidor responde 401 con la sesión activa, se cierra la sesión.
- **Servicios:** `ProductoService`, `PedidoService`, `ClienteService` y `AuthService` concentran todas las llamadas HTTP.

El token vence a las 2 horas. Si el servidor responde 401 con la sesión activa, la aplicación cierra la sesión y pide iniciar sesión de nuevo.
