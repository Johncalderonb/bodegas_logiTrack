# LogiTrack S.A. · Gestión y auditoría de bodegas

API REST en **Spring Boot** para un almacén de **consolas y videojuegos** (PlayStation, Nintendo y Xbox) con bodegas en varias ciudades de Colombia. Controla el inventario de cada bodega, registra entradas, salidas y transferencias, **audita automáticamente cada cambio** y protege todos los endpoints con **JWT**.

> Proyecto de Campuslands · Spring Boot K4 · John Faver Calderón Barragán ([@Johncalderonb](https://github.com/Johncalderonb))

## 🚀 API desplegada

| | URL |
|---|---|
| API | <https://bodegaslogitrack-production.up.railway.app> |
| Swagger | <https://bodegaslogitrack-production.up.railway.app/swagger-ui/index.html> |

Desplegada en **Railway** con MySQL. Para probarla en Swagger: `POST /auth/login` con `admin@logitrack.com` / `Admin2026*`, copie el token y péguelo en **Authorize**.

**Documentación:** [Guía del proyecto (HTML)](docs/guia-proyecto.html) · [Arquitectura](docs/ARQUITECTURA.md) · [Manual de usuario](docs/MANUAL_USUARIO.md). Todas las clases tienen Javadoc.

![Dashboard](docs/img/dashboard.jpg)

---

## Contenido

1. [Funcionalidades](#funcionalidades)
2. [Tecnologías](#tecnologías)
3. [Cómo ejecutarlo](#cómo-ejecutarlo)
4. [Usuarios de prueba](#usuarios-de-prueba)
5. [Autenticación con JWT](#autenticación-con-jwt)
6. [Endpoints](#endpoints)
7. [Errores](#errores)
8. [Pruebas con Postman](#pruebas-con-postman)
9. [Estructura del proyecto](#estructura-del-proyecto)
10. [Documentación adicional](#documentación-adicional)

---

## Funcionalidades

| Módulo | Qué hace |
|---|---|
| **Sedes** | Departamentos → ciudades → bodegas (datos normalizados). Las bodegas se filtran por departamento o ciudad. |
| **Productos** | Catálogo con SKU único: cada producto se crea **una sola vez**. Su stock total se calcula sumando todas las bodegas. |
| **Inventario** | Tabla intermedia `bodega_producto` con la cantidad de cada producto en cada bodega. Consulta de **stock bajo** (menos de 10). |
| **Movimientos** | **ENTRADA** suma (y crea la fila si no existía) · **SALIDA** resta validando stock · **TRANSFERENCIA** resta en origen y suma en destino. Todo en una transacción: si un producto falla, no se guarda nada. Valida la capacidad de la bodega. |
| **Auditoría** | Un `EntityListener` de JPA registra cada INSERT, UPDATE y DELETE con usuario, fecha, entidad y los valores **antes/después en JSON (Jackson)**. |
| **Usuarios** | Registro público (queda **PENDIENTE**). El ADMIN acepta (ACTIVO + bodega), declina (se elimina) o despide (INACTIVO). |
| **Login** | 4 respuestas: credenciales incorrectas, solicitud en aprobación, login exitoso y usuario desvinculado. |
| **Roles** | ADMIN ve todo. EMPLEADO solo ve y mueve el inventario **de su bodega**. |
| **Reportes** | Dashboard: stock y % de ocupación por bodega, valor del inventario, productos más movidos, movimientos por mes y unidades por plataforma. |

## Tecnologías

- Java 17 · Spring Boot 4.1.2 · Maven
- Spring Data JPA / Hibernate · MySQL 8
- Spring Security + JWT (jjwt 0.11.5) · BCrypt
- Jakarta Validation · Lombok · Jackson
- springdoc-openapi (Swagger UI)
- Frontend: HTML, CSS y JavaScript (repositorio aparte), Chart.js

## Cómo ejecutarlo

### Requisitos
- JDK 17 o superior
- MySQL 8 corriendo en `localhost:3306`

### 1. Configurar la conexión
Las credenciales **no se suben a GitHub**. Cree el archivo `src/main/resources/application-local.properties` (está en `.gitignore`):

```properties
DB_HOST=localhost
DB_PORT=3306
DB_NAME=logitrack_db
DB_USER=root
DB_PASSWORD=su_contraseña_de_mysql
```

`application.properties` lee esas variables con `${DB_HOST}`, `${DB_PASSWORD}`, etc. En producción se definen como variables de entorno.

### 2. Ejecutar
```bash
./mvnw spring-boot:run        # Linux / Mac
mvnw.cmd spring-boot:run      # Windows
```
o desde IntelliJ con `LogitrackApplication`.

Al arrancar:
1. Se crea la base `logitrack_db` si no existe (`createDatabaseIfNotExist=true`).
2. **`schema.sql`** crea las tablas (`CREATE TABLE IF NOT EXISTS`, nunca borra datos).
3. **`data.sql`** carga los datos de ejemplo **una sola vez** (controlado con la tabla `datos_semilla`).
4. Hibernate **valida** que las entidades coincidan con el esquema (`ddl-auto=validate`).

### 3. Probar
- Swagger: <http://localhost:8080/swagger-ui/index.html>
- Postman: colecciones en [`docs/postman`](docs/postman)

### Despliegue en Railway

El servicio se crea desde este repositorio (Railway detecta Maven y Java automáticamente) en el mismo proyecto que la base MySQL, con estas variables:

```properties
DB_HOST=${{MySQL.MYSQLHOST}}
DB_PORT=${{MySQL.MYSQLPORT}}
DB_NAME=logitrack_db
DB_USER=${{MySQL.MYSQLUSER}}
DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}
JWT_SECRET=${{secret(64)}}
CORS_ORIGINS=http://127.0.0.1:5500,http://localhost:5500,https://<dominio>.up.railway.app
```

`JWT_SECRET` la genera Railway: en producción nunca se usa la clave de desarrollo del repositorio. `CORS_ORIGINS` debe incluir el dominio público para que Swagger funcione en producción.

### Variables de entorno opcionales

| Variable | Por defecto | Uso |
|---|---|---|
| `JWT_SECRET` | clave de desarrollo | Clave para firmar el token (mínimo 32 caracteres). **Cambiarla en producción.** |
| `JWT_EXPIRACION` | `480` | Minutos que dura el token |
| `CORS_ORIGINS` | `http://127.0.0.1:5500,http://localhost:5500` | Orígenes del frontend |
| `SQL_INIT_MODE` | `always` | `never` para no ejecutar `schema.sql` / `data.sql` |
| `ADMIN_CORREO` / `ADMIN_PASSWORD` | `admin@logitrack.com` / `Admin2026*` | Administrador inicial si la base no tiene ninguno |

## Usuarios de prueba

Cargados por `data.sql` (contraseñas guardadas con BCrypt):

| Correo | Contraseña | Rol | Estado | Bodega |
|---|---|---|---|---|
| admin@logitrack.com | `Admin2026*` | ADMIN | ACTIVO | Todas |
| carlos.ramirez@logitrack.com | `Empleado2026*` | EMPLEADO | ACTIVO | Central Bucaramanga |
| daniela.perez@logitrack.com | `Empleado2026*` | EMPLEADO | ACTIVO | Floridablanca |
| valentina.rios@logitrack.com | `Empleado2026*` | EMPLEADO | ACTIVO | Medellín |
| andres.morales@logitrack.com | `Empleado2026*` | EMPLEADO | ACTIVO | Bogotá Norte |
| sofia.herrera@logitrack.com | `Empleado2026*` | EMPLEADO | **PENDIENTE** | — |
| julian.castro@logitrack.com | `Empleado2026*` | EMPLEADO | **INACTIVO** | Floridablanca |

Datos incluidos: 4 departamentos, 5 ciudades, 5 bodegas, 4 categorías, 16 productos y 26 movimientos (julio a diciembre de 2026). El inventario es el resultado exacto de aplicar esos movimientos.

## Autenticación con JWT

Todos los endpoints exigen token excepto `/auth/login`, `/auth/register` y Swagger.

**1. Iniciar sesión**
```http
POST /auth/login
Content-Type: application/json

{ "correo": "admin@logitrack.com", "contrasena": "Admin2026*" }
```

**Respuesta 200**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbkBsb2dpdHJhY2suY29tIiwicm9sIjoiQURNSU4i...",
  "tipo": "Bearer",
  "expiraEnMinutos": 480,
  "mensaje": "Login exitoso",
  "usuarioId": 1,
  "nombre": "Administrador LogiTrack",
  "correo": "admin@logitrack.com",
  "rol": "ADMIN",
  "bodegaId": null,
  "bodega": null
}
```

**2. Usar el token** en cada petición:
```http
GET /api/bodegas
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Los 4 resultados del login**

| Caso | Código | `errorCode` | Mensaje |
|---|---|---|---|
| Correo o contraseña incorrectos | 401 | `BAD_CREDENTIALS` | Usuario o contraseña incorrectos |
| Solicitud sin aprobar | 403 | `USER_PENDING` | Su solicitud se encuentra en aprobación |
| Usuario activo | 200 | — | Login exitoso |
| Usuario despedido | 403 | `USER_INACTIVE` | Ya no tiene acceso: usuario desvinculado |

El filtro JWT también verifica en cada petición que el usuario siga **ACTIVO**: si el administrador lo despide, su token deja de funcionar de inmediato.

Explicación completa del token (estructura, firma y flujo) en [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md#autenticación-jwt).

## Endpoints

🔓 público · 🔒 requiere token · 👑 solo ADMIN

### Autenticación
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/auth/login` 🔓 | Login: devuelve el token |
| POST | `/auth/register` 🔓 | Solicitud de acceso (queda PENDIENTE) |

### Usuarios
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/usuarios?estado=&bodegaId=` 👑 | Listar (filtro PENDIENTE, ACTIVO, INACTIVO o bodega) |
| GET | `/api/usuarios/{id}` 👑 | Buscar por id |
| GET | `/api/usuarios/perfil` 🔒 | Usuario de la sesión |
| PATCH | `/api/usuarios/{id}/estado` 👑 | `{ "accion": "ACEPTAR" \| "DECLINAR" \| "DESPEDIR", "bodegaId": 1 }` |
| PATCH | `/api/usuarios/{id}/bodega` 👑 | Cambiar la bodega asignada |

### Sedes, categorías, bodegas y productos
Cada recurso tiene `GET` (lista), `GET /{id}`, `POST`, `PUT /{id}` y `DELETE /{id}`. Crear, editar y eliminar es 👑; consultar es 🔒.

| Recurso | Ruta base | Extras |
|---|---|---|
| Departamentos | `/api/departamentos` | |
| Ciudades | `/api/ciudades` | `GET /departamento/{id}` |
| Categorías | `/api/categorias` | |
| Bodegas | `/api/bodegas` | `GET ?departamentoId=` · `GET ?ciudadId=` (filtro por sede) |
| Productos | `/api/productos` | `GET ?nombre=&categoriaId=&plataforma=` · `GET /sku/{sku}` |

No se puede eliminar un registro que tenga datos asociados (un departamento con ciudades, una bodega con inventario, un producto con movimientos...): la API responde 400 con el motivo.

### Inventario
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/inventario/bodega/{id}` 🔒 | Productos y cantidades de una bodega (el empleado solo la suya) |
| GET | `/api/inventario/producto/{id}` 🔒 | En qué bodegas está un producto |
| GET | `/api/inventario/stock-bajo?limite=10&bodegaId=` 🔒 | Productos con stock bajo |

### Movimientos
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/movimientos` 🔒 | Registrar ENTRADA, SALIDA o TRANSFERENCIA |
| GET | `/api/movimientos?tipo=&bodegaId=&desde=&hasta=` 🔒 | Historial (movimientos **entre fechas**) |
| GET | `/api/movimientos/{id}` 🔒 | Detalle con productos |
| PATCH | `/api/movimientos/{id}/observacion` 🔒 | Corregir la observación |
| DELETE | `/api/movimientos/{id}` 👑 | Anular: revierte el inventario |

```json
{
  "tipo": "TRANSFERENCIA",
  "bodegaOrigenId": 1,
  "bodegaDestinoId": 5,
  "observacion": "Reabastecer Cali para Navidad",
  "detalles": [
    { "productoId": 1, "cantidad": 5 },
    { "productoId": 12, "cantidad": 10 }
  ]
}
```
ENTRADA lleva solo `bodegaDestinoId`; SALIDA solo `bodegaOrigenId`. El usuario se toma del token.

### Auditoría 👑
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/auditorias?usuario=&entidad=&tipo=&desde=&hasta=` | Filtros por **usuario** y por **tipo de operación** (y entidad y fechas) |
| GET | `/api/auditorias/{id}` | Una auditoría |
| GET | `/api/auditorias/historial/{entidad}/{id}` | Todos los cambios de un registro |

### Reportes 👑
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/reportes/resumen?desde=&hasta=` | Todo el dashboard (sin fechas: mes actual) |
| GET | `/api/reportes/stock-bodegas` | Stock total, valor y % de ocupación por bodega |
| GET | `/api/reportes/productos-mas-movidos?top=5&desde=&hasta=` | Ranking de productos |
| GET | `/api/reportes/movimientos-por-mes?desde=&hasta=` | Movimientos por mes y tipo |

## Errores

El `@RestControllerAdvice` (`GlobalExceptionHandler`) responde siempre en JSON:

```json
{
  "timestamp": "2026-12-04T20:00:00",
  "status": 400,
  "message": "Stock insuficiente de PS5-SLIM-1TB en Bodega Cali: disponible 6, solicitado 10",
  "errorCode": "BUSINESS_RULE_VIOLATION"
}
```

| Código | `errorCode` | Cuándo |
|---|---|---|
| 400 | `VALIDATION_FAILED` | Falla un `@Valid` (trae `errors` con un mensaje por campo) |
| 400 | `BUSINESS_RULE_VIOLATION` | Regla de negocio: stock insuficiente, nombre repetido, no se puede eliminar... |
| 400 | `BAD_REQUEST` / `TYPE_MISMATCH` | JSON mal escrito / parámetro con tipo equivocado |
| 401 | `UNAUTHORIZED` / `BAD_CREDENTIALS` | Sin token, token inválido o expirado / login fallido |
| 403 | `ACCESS_DENIED` / `USER_PENDING` / `USER_INACTIVE` | Sin permiso para la acción / login de un usuario no activo |
| 404 | `RESOURCE_NOT_FOUND` / `ERROR_NO_HANDLER_FOUND` | El registro o la ruta no existe |
| 500 | `INTERNAL_SERVER_ERROR` | Error no controlado |

## Pruebas con Postman

En [`docs/postman`](docs/postman) hay 11 colecciones (126 peticiones) con el resultado esperado y tests automáticos:

`0. Auth (JWT)` · `1. Usuarios` · `2. Departamentos` · `3. Ciudades` · `4. Categorías` · `5. Bodegas` · `6. Productos` · `7. Movimientos` · `8. Inventario` · `9. Auditoría` · `10. Reportes`

1. Importe los archivos en Postman (*Import*). Por defecto apuntan a `http://localhost:8080`; para usar la API desplegada cambie la variable `baseUrl` de cada colección a `https://bodegaslogitrack-production.up.railway.app`.
2. Ejecute **0. Auth → 1. Login ADMIN** y copie el `token`.
3. Péguelo en **Authorization → Bearer Token** de cada colección.
4. Ejecute cada colección en orden (Run collection). Lo que se crea se elimina o anula al final, así que se pueden repetir.

## Estructura del proyecto

```
src/main/java/com/k4/logitrack
├── auditoria/      AuditoriaListener (EntityListener), AuditoriaSnapshot, AuditoriaRegistrador
├── auth/           AuthController, LoginRequest, RegisterRequest, AuthResponse
├── config/         SecurityConfig, OpenApiConfig, DataInitializer
├── controller/     Un controller REST por recurso
├── dto/request     Records con validaciones (@NotBlank, @Positive, @Size...)
├── dto/response    Records de respuesta y de reportes
├── exception/      GlobalExceptionHandler, ErrorResponse y excepciones propias
├── mapper/         dtoToEntity / entityToDto / updateEntityFromDto
├── model/          Entidades JPA y enums
├── repository/     JpaRepository + consultas JPQL avanzadas
├── security/       JwtService, JwtFilter, UsuarioDetailsService, UsuarioActual
└── service/        Interfaces + impl/ con la lógica de negocio
src/main/resources
├── application.properties
├── schema.sql      Tablas, llaves, restricciones e índices
└── data.sql        Datos de ejemplo
docs/
├── ARQUITECTURA.md     Arquitectura, modelo de datos, auditoría y JWT
├── MANUAL_USUARIO.md   Manual corto del frontend
├── postman/            Colecciones de Postman
└── img/                Capturas
```

## Documentación adicional

- [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md): capas, modelo entidad-relación, reglas de inventario, auditoría y ejemplo completo de JWT.
- [docs/MANUAL_USUARIO.md](docs/MANUAL_USUARIO.md): cómo usar el sistema como administrador o como empleado.
- Frontend (HTML, CSS y JS): repositorio aparte `frontend-logitrack`.
