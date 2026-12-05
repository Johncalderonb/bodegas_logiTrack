# LogiTrack · Manual de usuario

Guía corta para usar LogiTrack desde el navegador.

## Antes de empezar

1. Abra la carpeta `frontend-logitrack` en VS Code y haga clic en **Go Live** (Live Server).
2. Entre a `http://127.0.0.1:5500/index.html` (o a la ruta que muestre Live Server).
3. En la pantalla de login, el selector **Servidor** indica a qué API se conecta:
   - **Railway (producción)** — opción por defecto, usa la API desplegada en `https://bodegaslogitrack-production.up.railway.app`. No necesita levantar nada.
   - **Local** — usa `http://localhost:8080`; primero inicie el backend (ver el [README](../README.md#cómo-ejecutarlo)).

## 1. Solicitar acceso

1. En la pantalla de inicio haga clic en **Solicita tu acceso**.
2. Llene nombre, apellido, dirección, rol, correo y contraseña (mínimo 8 caracteres, con letras y números).
3. Al enviar, la solicitud queda **pendiente** hasta que el administrador la apruebe y le asigne una bodega.

## 2. Iniciar sesión

Escriba su correo y su contraseña. El sistema responde con uno de estos mensajes:

| Mensaje | Qué significa |
|---|---|
| 🟢 **Login exitoso** | Entra al panel. |
| 🟡 **Su solicitud se encuentra en aprobación** | El administrador todavía no ha aceptado su registro. |
| ⚪ **Ya no tiene acceso: usuario desvinculado** | El administrador lo desvinculó. |
| 🔴 **Usuario o contraseña incorrectos** | Revise los datos. |

![Login con solicitud pendiente](img/login-pendiente.jpg)

La sesión dura 8 horas. Use **Cerrar sesión** al terminar.

## 3. Menú según el rol

| Opción | Administrador | Empleado |
|---|:-:|:-:|
| Dashboard | ✅ | |
| Inventario (todas las bodegas) | ✅ | |
| Mi bodega | | ✅ |
| Movimientos | ✅ todas | ✅ solo su bodega |
| Productos | ✅ crear y editar | ✅ consultar |
| Bodegas, Sedes, Categorías | ✅ | |
| Usuarios (solicitudes) | ✅ | |
| Auditoría | ✅ | |

---

## Administrador

### Dashboard
- Tarjetas: unidades y valor del inventario, bodegas y productos, movimientos del mes, productos con stock bajo y solicitudes pendientes.
- Gráficos: unidades por bodega, movimientos de los últimos 6 meses, los 5 productos más movidos del mes y unidades por plataforma.
- Tabla de ocupación de cada bodega.
- Elija el **mes** arriba a la derecha y pulse **⟳ Actualizar** para recargar los datos.

### Usuarios
- **Solicitudes:** **Aceptar** (elija la bodega del empleado) o **Declinar** (la solicitud se elimina).
- **Activos:** **Cambiar bodega** o **Despedir**. Un usuario despedido pierde el acceso de inmediato.
- **Desvinculados:** **Reactivar**.

### Inventario
Elija una bodega para ver sus productos y cantidades. Las filas naranjas tienen **stock bajo** (menos de 10). Haga clic en el nombre de un producto para ver en qué bodegas está. El botón **⚠️ Ver stock bajo** muestra todos los productos por agotarse.

### Bodegas, Sedes y Categorías
Crear, editar y eliminar. Las bodegas se filtran por departamento y ciudad y muestran su % de ocupación. No se puede eliminar algo que tenga datos asociados (por ejemplo, una bodega con inventario): el sistema explica el motivo.

### Productos
Cada producto se crea **una sola vez** con un SKU único. El stock no se escribe aquí: entra con un movimiento de **ENTRADA**.

### Auditoría
Lista de todos los cambios del sistema. Filtre por usuario, entidad, operación (INSERT, UPDATE, DELETE) y fechas. **Ver** muestra los valores antes y después, con los cambios resaltados.

---

## Movimientos (administrador y empleado)

1. Pulse **＋ Registrar movimiento**.
2. Elija el tipo:
   - **ENTRADA**: llega mercancía a una bodega (suma).
   - **SALIDA**: venta o despacho (resta).
   - **TRANSFERENCIA**: de una bodega a otra.
3. Elija las bodegas. El empleado no puede cambiar la suya.
4. Agregue los productos y las cantidades. Debajo de cada uno se ve lo **disponible en origen**: en rojo si no alcanza.
5. Pulse **Registrar**. Si algún producto no tiene stock suficiente o la bodega no tiene capacidad, **no se guarda nada** y se muestra el motivo.

![Registrar movimiento](img/movimiento.jpg)

En el historial puede filtrar por tipo, bodega y fechas. **Ver** muestra los productos del movimiento y permite corregir la observación. Solo el administrador puede **anular** un movimiento, lo que devuelve el inventario a como estaba.

## Empleado: Mi bodega

El empleado ve solo el inventario de su bodega, con buscador y filtro por plataforma, y el botón **⚠️ Ver stock bajo**.

![Mi bodega](img/empleado-mi-bodega.jpg)
