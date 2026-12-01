# Ecommerce Electrodomésticos — Avance 2

API REST de una tienda de electrodomésticos hecha con Spring Boot. En este avance los datos ya se guardan en MySQL con JPA/Hibernate y los endpoints están protegidos con Spring Security.

Curso: Desarrollo Web Integrado.

## Tecnologías

- Java 17
- Spring Boot 4.1.1 (Spring Web, Spring Data JPA, Spring Security, OAuth2 Resource Server para JWT)
- MySQL (con XAMPP y phpMyAdmin)
- Maven

## Cómo ejecutarlo

1. Abre XAMPP y enciende **MySQL** (no hace falta Apache).
2. Entra a phpMyAdmin (`http://localhost/phpmyadmin`) y crea la base de datos `ecommerce_electrodomesticos` (cotejamiento `utf8mb4_general_ci`). Si no la creas, la aplicación intenta crearla sola.
3. Revisa `src/main/resources/application.properties`. Por defecto usa el usuario `root` sin contraseña, que es lo normal en XAMPP.
4. Ejecuta el proyecto:

```
mvn spring-boot:run
```

El servidor queda en `http://localhost:8080`. Al arrancar, Hibernate crea las tablas y se cargan datos de prueba (solo si las tablas están vacías).

Si Hibernate marca un error de dialecto con XAMPP (que usa MariaDB), agrega esta línea en `application.properties`:

```
spring.jpa.database-platform=org.hibernate.dialect.MariaDBDialect
```

## Usuarios de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | admin@correo.com | admin1234 |
| CLIENTE | juan@correo.com | 12345678 |
| CLIENTE | maria@correo.com | 87654321 |
| CLIENTE | carlos@correo.com | 11223344 |

## Seguridad

La autenticación usa **JWT** con Spring Security (Resource Server). Las contraseñas se guardan encriptadas con BCrypt.

Flujo:

1. El usuario envía su correo y contraseña a `POST /api/auth/login`.
2. Si son correctos, el backend crea un token JWT firmado (HS256) que lleva el correo, el rol y la fecha de vencimiento (2 horas) y lo devuelve junto con los datos del usuario.
3. En cada petición posterior el cliente envía el token en el header `Authorization: Bearer <token>`.
4. Spring Security valida la firma y el vencimiento, y según el rol permite o no el acceso.

En Hoppscotch: haz `POST /api/auth/login`, copia el valor de `token` de la respuesta y en la pestaña **Authorization** elige **Bearer Token** y pégalo.

La clave con la que se firman los tokens está en `application.properties` (`jwt.secret`). En producción se define con la variable de entorno `JWT_SECRET`.

| Acceso | Endpoints |
|---|---|
| Público | login, registro y recuperar contraseña |
| Cualquier usuario autenticado | ver productos y `GET /api/auth/perfil` |
| Solo ADMIN | crear, editar y eliminar productos; todo `/api/administradores/**` |
| Solo CLIENTE | `/api/pedidos/**` y editar su perfil |

Una cuenta desactivada por el administrador no puede iniciar sesión. Un token vencido o inválido recibe 401, y un token válido sin el rol necesario recibe 403.

## Endpoints

### Autenticación

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/auth/login` | Iniciar sesión (ADMIN o CLIENTE) y obtener el token JWT |
| GET | `/api/auth/perfil` | Datos del usuario del token y su rol |

### Clientes

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/clientes/registro` | Registrar un cliente |
| POST | `/api/clientes/login` | Verificar credenciales |
| POST | `/api/clientes/recuperar-password` | Cambiar contraseña con el correo registrado |
| PUT | `/api/clientes/{id}/perfil` | Editar el propio perfil |

### Productos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/productos` | Listar (opcional `?nombre=texto`) |
| GET | `/api/productos/disponibles` | Solo productos con stock |
| GET | `/api/productos/{id}` | Ver un producto |
| POST | `/api/productos` | Crear |
| PUT | `/api/productos/{id}` | Editar |
| DELETE | `/api/productos/{id}` | Eliminar |

### Pedidos

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/pedidos` | Crear un pedido |
| GET | `/api/pedidos/mis-pedidos` | Historial del cliente |
| PATCH | `/api/pedidos/{id}/cancelar` | Cancelar un pedido pendiente |

Ejemplo de body para crear un pedido:

```json
{
  "items": [
    { "productoId": 1, "cantidad": 2 },
    { "productoId": 3, "cantidad": 1 }
  ]
}
```

### Administrador

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/administradores/clientes` | Listar clientes |
| PATCH | `/api/administradores/clientes/{id}/estado?activo=false` | Activar o desactivar una cuenta |
| GET | `/api/administradores/pedidos` | Ver todos los pedidos (opcional `?estado=PENDIENTE`) |

### Reportes (solo ADMIN)

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/administradores/reportes/resumen` | Clientes, productos, pedidos por estado y monto vendido (pedidos no cancelados) |
| GET | `/api/administradores/reportes/productos-mas-vendidos` | Los 5 productos con más unidades en pedidos no cancelados |
| GET | `/api/administradores/reportes/stock-bajo` | Productos con stock igual o menor a `?limite=` (por defecto 5) |

## Modelo de datos

- **Cliente** 1 — N **Pedido**
- **Pedido** 1 — N **DetallePedido**
- **DetallePedido** N — 1 **Producto**
- **Administrador** es independiente.

`DetallePedido` guarda la cantidad y el precio del producto al momento de comprar.

## Estructura del proyecto

```
com.electrodomesticos.ecommerce
 ├─ controller/   endpoints REST
 ├─ service/      lógica de negocio y reglas
 ├─ repository/   interfaces de Spring Data JPA (consultas derivadas y JPQL)
 ├─ entity/       entidades JPA y sus relaciones
 ├─ dto/          objetos de entrada y de respuesta
 ├─ security/     configuración de Spring Security
 ├─ exception/    manejo de errores centralizado
 └─ config/       carga de datos iniciales
```

## Reglas de negocio

1. El correo del cliente es único.
2. La contraseña tiene un mínimo de 8 caracteres.
3. Solo inicia sesión una cuenta activa.
4. Si el administrador desactiva una cuenta, el cliente no puede entrar hasta que se reactive.
5. La recuperación de contraseña solo funciona con un correo registrado.
6. El cliente solo edita su propio perfil y solo cancela sus propios pedidos.
7. Solo el administrador lista usuarios, cambia su estado y gestiona productos.
8. Al crear un pedido se descuenta el stock; si no alcanza, el pedido se rechaza.
9. Solo se puede cancelar un pedido pendiente, y al cancelarlo el stock se devuelve.
10. Un producto que ya está en algún pedido no se puede eliminar.
