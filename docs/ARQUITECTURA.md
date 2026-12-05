# LogiTrack · Documento de arquitectura

Este documento explica cómo está construido el backend de LogiTrack: sus capas, el modelo de datos, las reglas del inventario, la auditoría automática y la seguridad con JWT (incluye un ejemplo completo de token).

---

## 1. Arquitectura por capas

La API sigue la arquitectura en capas trabajada en clase: cada capa solo conoce a la de abajo.

```mermaid
flowchart LR
    FE["Frontend<br/>HTML · CSS · JS"] -->|"JSON + Bearer token"| F["JwtFilter"]
    F --> C["Controller<br/>@RestController"]
    C -->|"DTO request (@Valid)"| S["Service<br/>interfaz + impl"]
    S --> M["Mapper"]
    S --> R["Repository<br/>JpaRepository + JPQL"]
    R --> DB[("MySQL")]
    R -. "eventos JPA" .-> A["AuditoriaListener"]
    A --> DB
    C -. "excepciones" .-> H["GlobalExceptionHandler"]
```

| Capa | Paquete | Responsabilidad |
|---|---|---|
| Controller | `controller`, `auth` | Recibe la petición HTTP, valida el DTO con `@Valid`, devuelve el código HTTP correcto (201, 204...). Documentado con anotaciones de Swagger. |
| DTO | `dto.request`, `dto.response` | `record` de Java. Los request llevan las validaciones (`@NotBlank`, `@Positive`, `@Size`, `@Pattern`); los response nunca exponen la contraseña. |
| Service | `service`, `service.impl` | Toda la lógica de negocio y las transacciones (`@Transactional`). El contrato (interfaz) está separado de la implementación. |
| Mapper | `mapper` | Convierte DTO ↔ entidad (`dtoToEntity`, `entityToDto`, `updateEntityFromDto`). |
| Repository | `repository` | Acceso a datos con Spring Data: métodos derivados (`findByCorreo`) y consultas JPQL para los reportes. |
| Model | `model` | Entidades JPA y enums. |
| Seguridad | `security`, `config` | JWT, filtro, carga de usuarios, CORS y Swagger. |
| Auditoría | `auditoria` | Listener de JPA que registra cada cambio. |
| Errores | `exception` | `GlobalExceptionHandler` con respuestas JSON uniformes. |

---

## 2. Modelo de datos

```mermaid
erDiagram
    DEPARTAMENTO ||--o{ CIUDAD : tiene
    CIUDAD ||--o{ BODEGA : tiene
    USUARIO |o--o| BODEGA : "trabaja en / encargado de"
    CATEGORIA ||--o{ PRODUCTO : clasifica
    BODEGA ||--o{ BODEGA_PRODUCTO : guarda
    PRODUCTO ||--o{ BODEGA_PRODUCTO : "está en"
    USUARIO ||--o{ MOVIMIENTO : registra
    BODEGA |o--o{ MOVIMIENTO : "origen / destino"
    MOVIMIENTO ||--|{ MOVIMIENTO_DETALLE : contiene
    PRODUCTO ||--o{ MOVIMIENTO_DETALLE : "se mueve en"

    BODEGA_PRODUCTO {
        bigint bodega_id FK
        bigint producto_id FK
        int cantidad "UNIQUE(bodega_id, producto_id)"
    }
    MOVIMIENTO {
        datetime fecha
        varchar tipo "ENTRADA | SALIDA | TRANSFERENCIA"
        bigint bodega_origen_id "null en ENTRADA"
        bigint bodega_destino_id "null en SALIDA"
    }
    AUDITORIA {
        varchar tipo_operacion "INSERT | UPDATE | DELETE"
        datetime fecha_hora
        varchar usuario "correo del token"
        varchar entidad
        json valores_anteriores
        json valores_nuevos
    }
```

Decisiones de diseño (notas del instructor):

- **Sedes normalizadas:** `departamento → ciudad → bodega`. Las bodegas se filtran por departamento navegando la relación (`findByCiudadDepartamentoId`).
- **El producto se crea una sola vez.** La cantidad por bodega vive en la tabla intermedia `bodega_producto`, con restricción única `(bodega_id, producto_id)`.
- **Stock total calculado:** `Producto.stock` usa `@Formula` (suma de `bodega_producto`), así nunca se desincroniza.
- **`movimiento` + `movimiento_detalle`:** un movimiento puede llevar varios productos.
- **Cada usuario está ligado a una bodega**; el administrador puede no tener una.
- **Auditoría** sin llaves foráneas: guarda el nombre de la entidad y su id, y sobrevive aunque el registro se elimine.
- Las tablas las crea `schema.sql` (con `CHECK`, `UNIQUE`, índices y llaves foráneas) y Hibernate solo valida (`ddl-auto=validate`).

---

## 3. Reglas del inventario

```mermaid
flowchart TD
    A["POST /api/movimientos"] --> B{"¿Bodegas correctas<br/>para el tipo?"}
    B -- no --> X["400 BUSINESS_RULE_VIOLATION"]
    B -- sí --> C{"¿Es EMPLEADO y la bodega<br/>no es la suya?"}
    C -- sí --> Y["403 ACCESS_DENIED"]
    C -- no --> D{"¿Cabe en la bodega destino?"}
    D -- no --> X
    D -- sí --> E["Por cada producto"]
    E --> F{"Tipo"}
    F -- ENTRADA --> G["sumar(destino)<br/>crea la fila si no existe"]
    F -- SALIDA --> H["restar(origen)<br/>valida stock"]
    F -- TRANSFERENCIA --> I["restar(origen) + sumar(destino)"]
    H -- "stock insuficiente" --> Z["400 y ROLLBACK de todo"]
    G & H & I --> J["Guardar movimiento y detalles → 201"]
```

- **Todo o nada:** `registrar()` es `@Transactional`. Si el tercer producto no tiene stock, los dos primeros también se deshacen.
- **Concurrencia:** la fila de inventario se lee con `@Lock(PESSIMISTIC_WRITE)` (`SELECT ... FOR UPDATE`), así dos salidas simultáneas no dejan el stock en negativo.
- **Historial:** si una SALIDA deja un producto en 0, la fila se conserva.
- **Corrección:** las cantidades de un movimiento no se editan. El ADMIN lo **anula** (`DELETE`), lo que aplica el movimiento al revés, y lo registra de nuevo. Si la mercancía ya salió de la bodega, no se puede anular.
- **Permisos por rol:** el EMPLEADO solo registra ENTRADAS a su bodega y SALIDAS o TRANSFERENCIAS desde su bodega, y solo consulta su inventario y sus movimientos.

---

## 4. Auditoría automática

Todas las entidades heredan de `EntidadAuditable` (`@MappedSuperclass` con `@EntityListeners(AuditoriaListener.class)`), así que **ningún service tiene que acordarse de auditar**.

```mermaid
sequenceDiagram
    participant S as Service
    participant H as Hibernate
    participant L as AuditoriaListener
    participant R as AuditoriaRegistrador
    participant DB as MySQL
    S->>H: findById(7)
    H->>L: @PostLoad → foto del "antes" (Map)
    S->>H: producto.setPrecio(...) y save()
    H->>L: @PostUpdate
    L->>L: compara antes vs después<br/>(si no cambió nada, no audita)
    L->>R: registrar(UPDATE, "Producto", 7, antes, después)
    R->>R: Jackson: Map → JSON<br/>usuario = correo del token
    Note over R: espera al commit (afterCommit)
    R->>DB: INSERT auditoria (transacción nueva)
```

| Operación | Evento JPA | `valores_anteriores` | `valores_nuevos` |
|---|---|---|---|
| INSERT | `@PostPersist` | `null` | JSON |
| UPDATE | `@PostLoad` + `@PostUpdate` | JSON | JSON |
| DELETE | `@PreRemove` | JSON | `null` |

Detalles:

- **Jackson** convierte el estado en JSON. Las relaciones se guardan solo como su id (`"categoriaId": 2`), las listas no se incluyen y **la contraseña siempre se guarda como `******`**.
- **Solo se audita lo que de verdad pasó:** el registro se escribe en `afterCommit`. Si una salida falla por stock insuficiente, no queda ninguna auditoría falsa.
- El usuario es el **correo del token** (`UsuarioActual`), o `sistema` si no hay sesión.

Ejemplo real (cambio de nombre de un producto):

```json
{
  "tipoOperacion": "UPDATE",
  "usuario": "admin@logitrack.com",
  "entidad": "Producto",
  "entidadId": 7,
  "valoresAnteriores": { "id": 7, "sku": "JUEGO-SPIDERMAN2", "nombre": "Marvels Spider-Man 2", "precio": "289000", "plataforma": "PLAYSTATION", "categoriaId": 2 },
  "valoresNuevos":     { "id": 7, "sku": "JUEGO-SPIDERMAN2", "nombre": "Marvel's Spider-Man 2", "precio": "289000", "plataforma": "PLAYSTATION", "categoriaId": 2 }
}
```

![Auditoría en el frontend](img/auditoria.jpg)

---

## 5. Autenticación JWT

### 5.1 Flujo

```mermaid
sequenceDiagram
    actor U as Usuario
    participant FE as Frontend
    participant AC as AuthController
    participant JS as JwtService
    participant JF as JwtFilter
    participant API as Controller protegido

    U->>FE: correo y contraseña
    FE->>AC: POST /auth/login
    AC->>AC: BCrypt.matches + estado del usuario
    alt PENDIENTE / INACTIVO / clave incorrecta
        AC-->>FE: 403 USER_PENDING / 403 USER_INACTIVE / 401 BAD_CREDENTIALS
    else ACTIVO
        AC->>JS: generarToken(correo, rol, nombre)
        JS-->>AC: token firmado HS256 (8 horas)
        AC-->>FE: 200 { token, rol, bodega, "Login exitoso" }
    end
    FE->>JF: GET /api/movimientos<br/>Authorization: Bearer <token>
    JF->>JS: validarToken → correo
    JF->>JF: ¿el usuario sigue ACTIVO?
    JF->>API: SecurityContext con el usuario
    API-->>FE: 200 datos
```

### 5.2 Ejemplo de token

Token generado por `JwtService` para el administrador (firmado con la clave de desarrollo):

```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbkBsb2dpdHJhY2suY29tIiwicm9sIjoiQURNSU4iLCJub21icmUiOiJBZG1pbmlzdHJhZG9yIExvZ2lUcmFjayIsImlhdCI6MTc5NjQ0MzIwMCwiZXhwIjoxNzk2NDcyMDAwfQ.JS_Rr9e4Soi--ySHC1t7UyBedibHzNT70_H_lfFi7_Y
```

Son tres partes en Base64URL separadas por puntos:

| Parte | Contenido decodificado | Para qué sirve |
|---|---|---|
| **Header** | `{ "alg": "HS256" }` | Algoritmo de firma |
| **Payload** | `{ "sub": "admin@logitrack.com", "rol": "ADMIN", "nombre": "Administrador LogiTrack", "iat": 1796443200, "exp": 1796472000 }` | Quién es (`sub` = correo), su rol, cuándo se emitió (`iat`) y cuándo vence (`exp` = `iat` + 8 horas) |
| **Firma** | `HMACSHA256(header + "." + payload, JWT_SECRET)` | Garantiza que nadie modificó el token. Si alguien cambia `"rol": "EMPLEADO"` por `"ADMIN"`, la firma deja de coincidir y la API responde 401. |

El payload **no está cifrado**, solo firmado: cualquiera puede leerlo en <https://jwt.io>. Por eso el token no lleva la contraseña ni datos sensibles.

### 5.3 Código

```java
//JwtService: genera el token (subject = correo, claims extra: rol y nombre)
return Jwts.builder()
        .setSubject(correo)
        .claim("rol", rol)
        .claim("nombre", nombre)
        .setIssuedAt(new Date(ahora))
        .setExpiration(new Date(ahora + expiracionMinutos * 60 * 1000))
        .signWith(getKey(), SignatureAlgorithm.HS256)
        .compact();
```

```java
//JwtFilter: en cada peticion lee "Authorization: Bearer <token>"
String correo = jwtService.validarToken(header.substring(7));
UserDetails usuario = usuarioDetailsService.loadUserByUsername(correo);
if (usuario.isEnabled()) { //solo usuarios ACTIVOS
    SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(usuario.getUsername(), null, usuario.getAuthorities()));
}
```

### 5.4 Configuración de seguridad

- **Rutas públicas:** `/auth/login`, `/auth/register`, Swagger (`/swagger-ui/**`, `/v3/api-docs/**`) y las peticiones `OPTIONS` (CORS). Todo lo demás exige token.
- **Sin sesiones** (`STATELESS`) y **sin CSRF**: cada petición trae su token.
- **Contraseñas con BCrypt.**
- **Roles:** no se aplican con anotaciones de Spring Security. El frontend muestra el menú según el rol (como indicó el instructor) y, además, los services validan con `UsuarioActual.exigirAdmin()` y devuelven 403 si un empleado intenta una acción de administrador.
- **CORS:** orígenes configurables con `CORS_ORIGINS` (por defecto Live Server, puerto 5500).
- **401 y 403 en JSON:** el `authenticationEntryPoint` responde con el mismo formato `ErrorResponse` que el `GlobalExceptionHandler`.

---

## 6. Manejo de errores

El `GlobalExceptionHandler` (`@RestControllerAdvice`) traduce cada excepción a un `ErrorResponse(timestamp, status, message, errorCode)`:

| Excepción | Código |
|---|---|
| `MethodArgumentNotValidException` (`@Valid`) | 400 `VALIDATION_FAILED` + mensajes por campo |
| `BusinessException` (reglas de negocio) | 400 `BUSINESS_RULE_VIOLATION` |
| `HttpMessageNotReadableException` (JSON mal escrito o enum inválido) | 400 `BAD_REQUEST` |
| `MethodArgumentTypeMismatchException` | 400 `TYPE_MISMATCH` |
| `DataIntegrityViolationException` | 400 `DATA_INTEGRITY_VIOLATION` |
| `LoginException` | 401 / 403 con su `errorCode` |
| `AccesoDenegadoException` | 403 `ACCESS_DENIED` |
| `ResourceNotFoundException` / `NoHandlerFoundException` | 404 |
| `Exception` | 500 `INTERNAL_SERVER_ERROR` |

---

## 7. Reportes del dashboard

Consultas JPQL con constructor (`SELECT new ...Dto(...)`) en los repositorios:

| Reporte | Consulta |
|---|---|
| Stock por bodega | `LEFT JOIN` bodega ↔ bodega_producto ↔ producto: unidades, productos distintos, valor (`SUM(cantidad × precio)`) y % de ocupación |
| Productos más movidos | `SUM(detalle.cantidad)` agrupado por producto, con `Pageable` para el top N y filtro por fechas |
| Movimientos por mes | `COUNT` agrupado por `YEAR(fecha)`, `MONTH(fecha)` y tipo |
| Unidades por plataforma | `SUM(cantidad)` agrupado por plataforma |
| Stock bajo | `cantidad < :limite` ordenado de menor a mayor |

`GET /api/reportes/resumen` reúne todo en una sola respuesta para que el dashboard cargue con una petición.

## 8. Despliegue

La API está desplegada en **Railway** junto a un servicio MySQL del mismo proyecto.

```mermaid
flowchart LR
    GH[GitHub<br/>bodegas_logiTrack] -->|push a master| RW[Railway<br/>build Maven + Java 21]
    RW --> API[API Spring Boot<br/>bodegaslogitrack-production.up.railway.app]
    API -->|JDBC| DB[(MySQL Railway<br/>logitrack_db)]
    FE[Frontend<br/>Live Server] -->|fetch + JWT| API
```

- Cada `push` a `master` vuelve a compilar y desplegar automáticamente.
- Las credenciales de la base se toman de las variables del servicio MySQL (`${{MySQL.MYSQLHOST}}`, etc.); no hay contraseñas en el código.
- `JWT_SECRET` la genera Railway, por lo que los tokens de producción no se pueden firmar con la clave de desarrollo.
- `schema.sql` crea las tablas si no existen y `data.sql` carga los datos de prueba una sola vez (tabla `datos_semilla`).
- `CORS_ORIGINS` incluye Live Server (`127.0.0.1:5500`, `localhost:5500`) y el propio dominio para que Swagger funcione.

| | URL |
|---|---|
| API | https://bodegaslogitrack-production.up.railway.app |
| Swagger | https://bodegaslogitrack-production.up.railway.app/swagger-ui/index.html |
| Repositorio | https://github.com/Johncalderonb/bodegas_logiTrack |
