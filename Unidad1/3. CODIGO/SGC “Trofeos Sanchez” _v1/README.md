# SGC · Trofeos Sánchez — Implementación según Jira (09/12/2026)

Aplicación web **Java (Jakarta EE 11) con arquitectura MVC** y base de datos **SQL Server**,
construida a partir de las carpetas *Casos de Uso*, *SRS* e *Interfaces*.

```
Codigo/
├── BaseDatos/SGC_Nivel0.sql          ← script de BD (tablas, vista, datos de prueba)
└── SGC_TrofeosSanchez/               ← proyecto Maven (abrir en NetBeans)
    ├── pom.xml
    └── src/main/
        ├── java/ec/trofeossanchez/sgc/
        │   ├── mediador/     MEDIATOR: MediadorSGC, MediadorSGCConcreto, Colega, Evento
        │   ├── estado/       STATE (login): ContextoAutenticacion, EstadoActiva, EstadoBloqueada, EstadoInactiva, EstadoSinCuenta
        │   ├── iterador/     ITERATOR (facturas): ColeccionFacturas, IteradorSecuencial, IteradorFiltrado, ResumenFacturas
        │   ├── config/       ConexionBD, InicializadorAplicacion (arma el mediador), OyenteSesion
        │   ├── modelo/       Rol, Modulo, Usuario, Factura, DetalleFactura, Pago, Proveedor, Producto, Categoria...
        │   ├── dao/          Acceso a datos (JDBC + PreparedStatement)
        │   ├── servicio/     Reglas de negocio; cada servicio es un colega del mediador
        │   ├── controlador/  Servlets + FiltroSeguridad (Validar Rol)
        │   └── util/         Formato dd/mm/aaaa y moneda, almacén de archivos adjuntos
        ├── resources/db.properties
        └── webapp/  css, js, WEB-INF/web.xml, WEB-INF/vistas/*.jsp
```

## 1. Alcance: lo finalizado en Jira al 09/12/2026

El alcance sigue el backlog del proyecto en Jira (tablero SCRUM). Se implementan las
**19 historias ya implementadas** (en Jira figuran *En curso*); las que siguen *Por hacer* y RF-PROV-02 quedan fuera.

| Bloque | Implementado | Historias (Jira) |
|---|---|---|
| **Administrar Sistema** | Iniciar sesión con bcrypt (bloqueo de 15 min al 5.º intento) · Cerrar sesión (explícito y por 30 min de inactividad) · Gestionar Usuarios (registrar, modificar, inactivar, inactivación automática por fecha de finalización) · Validar rol (menú y servidor) · Bitácora | RF-SIS-01, 02, 05, 06 · RNF-01, 02, 05, 07 |
| **Facturas** | Registrar con ítems de detalle, total automático y PDF opcional · Modificar (bloquea total y proveedor si hay pagos) · Filtros combinados · Panel (n.º de facturas, total y saldos) que se actualiza sin recargar | RF-FAC-01, 02, 03, 04 |
| **Pagos** | Registrar (monto ≤ saldo, fecha no futura, campos según forma de pago, evidencia opcional) · Filtros · Panel (total pagado, pendiente, vencidos) | RF-PAG-01, 02, 03 |
| **Proveedores** | Registrar con validación de RUC del SRI, RUC único, teléfono 0XXXXXXXXX y ciudad de lista · listado | RF-PROV-01 |
| **Productos** | Registrar con código AAA-NNNNN único y precio > 0 con 2 decimales · listado | RF-PROD-01 |
| **Categorías** | Registrar con código automático (CAT-NNN) y nombre único de 3 a 30 caracteres · Filtros por nombre y estado | RF-CAT-01, 03 |

**Fuera de alcance (no finalizado en Jira):** restablecer contraseña (RF-SIS-03), perfil
(RF-SIS-04), protección de sesiones (RNF-08), modificar/filtrar/panel/inactivar proveedores
(RF-PROV-02 a 05; PROV-02 está *En revisión*), productos (RF-PROD-02 a 05), categorías
(RF-CAT-02, 04, 05, 06), notificación de vencimientos (RF-PAG-04), reportes y exportación
(RF-REP-02 a 06) y RNF-03, 04, 06. Por eso se retiraron el módulo *Mi perfil*, la exportación
PDF/Excel y las alertas de vencimiento de la versión anterior.

## 2. Patrones de diseño aplicados

Se retiraron **Singleton** (`ConexionBD` es ahora una clase normal que se inyecta por
constructor) y **Strategy** (exportación, fuera del alcance de Jira). Se aplican:

### Patrón 1 — State (inicio de sesión, `estado/`)
El resultado de un intento de inicio de sesión depende del estado de la cuenta. En lugar de
una cadena de `if`, cada estado es una clase que resuelve el intento y decide la transición:

```
 AutenticacionServicio ──crea──► ContextoAutenticacion ──delega──► «interface» EstadoCuenta
                                                                     ▲    ▲     ▲      ▲
                                             EstadoActiva  EstadoBloqueada  EstadoInactiva  EstadoSinCuenta

 Activa ── clave correcta ─────────► sesión iniciada (contador a 0)
 Activa ── 5.º intento fallido ────► Bloqueada (15 min)
 Bloqueada ── pasan 15 min ────────► Activa (y reintenta)
 Activa/Bloqueada ── fecha fin ────► Inactiva
 Inactiva / SinCuenta ─────────────► siempre rechaza
```

### Patrón 2 — Iterator (facturas, `iterador/`)
Las facturas consultadas se guardan en `ColeccionFacturas` (agregado) y **solo se recorren
con iteradores**; la lista interna nunca sale de la clase.

* `IteradorFacturas`: interfaz (`tieneSiguiente`, `siguiente`, `reiniciar`).
* `IteradorSecuencial`: recorre todas las facturas.
* `IteradorFiltrado`: entrega solo las que cumplen una condición. La colección lo usa para
  `crearIteradorPorEstado` (filtro de estado de RF-FAC-03), `crearIteradorConSaldo`
  (facturas por pagar en RF-PAG-01) y `crearIteradorVencidas`.
* `ResumenFacturas.calcular(iterador)`: métricas del panel RF-FAC-04 (y del panel principal).
* La vista recorre la colección con `<c:forEach items="${facturas.recorrido}">`, un
  adaptador a `java.util.Iterator` sobre el iterador propio.

### Patrón 3 — Mediator (desacoplar los módulos, `mediador/`)
Cada servicio es un **colega** (`extends Colega`): conoce solo al mediador y nunca a otro servicio.

```
  FacturaServicio   PagoServicio   ProveedorServicio   ProductoServicio   CategoriaServicio
        │                │                 │                   │                 │
        └────────────────┴──────► MediadorSGCConcreto ◄────────┴─────────────────┘
                                 │                 │
                    AutenticacionServicio   UsuarioServicio   BitacoraServicio
```

* **Notificaciones:** los colegas avisan eventos (`Evento.PAGO_REGISTRADO`, `INICIO_FALLIDO`,
  `CUENTA_BLOQUEADA`, ...) y el mediador los audita en la bitácora. Ningún servicio conoce
  a `BitacoraServicio`.
* **Consultas entre módulos:** Pagos pide al mediador el saldo de la factura (con bloqueo de
  fila dentro de su transacción); Facturas le pregunta si la factura tiene pagos y si el
  proveedor y los productos están activos; Proveedores y Productos le piden las categorías activas.
* **Punto de acceso:** `InicializadorAplicacion` crea el mediador, registra los colegas y lo
  deja en el contexto de la aplicación; los servlets usan `mediador().facturas()`, etc.

> Se mantienen los patrones de arquitectura web: **MVC**, **DAO** e **Intercepting Filter**
> (`FiltroSeguridad`).

## 3. Mapeo MVC

| Capa | Elementos |
|---|---|
| **Modelo** | `modelo/*` (entidades y enums `Rol`/`Modulo` con la matriz de permisos), `dao/*`, `servicio/*`, `mediador/*`, `estado/*`, `iterador/*` |
| **Vista** | `WEB-INF/vistas/*.jsp` con JSTL (estilo tomado del prototipo de *Interfaces*) |
| **Controlador** | `controlador/*Servlet.java` y `FiltroSeguridad` |

## 4. Cómo ejecutarlo

**Requisitos:** JDK 21 o superior, NetBeans (con Maven), Payara Server 7 (Jakarta EE 11) y SQL Server.

1. **Base de datos:** abrir `BaseDatos/SGC_Nivel0.sql` en SSMS y ejecutarlo (F5).
   Crea la base `SGC_TrofeosSanchez`. Si ya existe, la borra y la vuelve a crear.
2. **Credenciales:** la app usa el login SQL local `sgc_app` (solo lectura/escritura sobre
   `SGC_TrofeosSanchez`); su clave de prueba está en `src/main/resources/db.properties`.
   En otra PC: crear el login (ver comentario al final del script SQL) o cambiar
   `db.usuario` / `db.clave`, o definir las variables de entorno
   `SGC_DB_USUARIO` y `SGC_DB_CLAVE`. SQL Server debe tener la autenticación mixta y TCP 1433 habilitados.
3. **NetBeans:** *File → Open Project* → `SGC_TrofeosSanchez`. Hacer *Clean and Build*
   (Maven descarga `jbcrypt` y `mssql-jdbc` la primera vez).
4. *Properties → Run →* servidor **Payara Server** → *Run*. Abrir
   `http://localhost:8080/SGC_TrofeosSanchez/`.

Al primer despliegue, la aplicación crea las cuentas de prueba con su contraseña cifrada con
bcrypt. El script SQL no contiene contraseñas. Los PDF de facturas y las evidencias de pago
se guardan en `<carpeta del usuario>/SGC_TrofeosSanchez/archivos` (configurable con
`archivos.carpeta` en `db.properties`).

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `bcriollo` | `Admin2026` |
| Analista de Compras | `dgualan` | `Analista2026` |
| Gerente General | `jsanchez` | `Gerente2026` |

### Pruebas sugeridas (criterios de aceptación)
* **State:** 4 claves incorrectas muestran *“Usuario o contraseña incorrectos”*; la 5.ª bloquea la
  cuenta 15 min, e incluso la clave correcta es rechazada mientras dure el bloqueo (RF-SIS-01).
  Una cuenta inactiva con la clave correcta muestra *“La cuenta se encuentra inactiva”*.
* **Iterator:** en Facturas, al elegir el estado *Parcial* el listado y el panel cambian sin recargar
  la página y coinciden con la BD (RF-FAC-03/04).
* **Mediator:** registrar un pago y abrir *Bitácora* como Administrador: aparece `PAGO_REGISTRADO`
  aunque `PagoServicio` no conoce a la bitácora (RNF-07).
* Registrar una factura con número repetido para el mismo proveedor muestra *“Esta factura ya fue
  registrada para este proveedor”*; con fecha de hace más de 30 días, *“Fecha fuera de rango”*.
* Un pago mayor al saldo muestra *“El monto excede el saldo pendiente”* (RF-PAG-01 CA-02).
* Cambiar el total o el proveedor de una factura con pagos muestra el mensaje de bloqueo (RF-FAC-02).
* Proveedor con RUC `1790012345001` → *“RUC inválido”*; con `1790012344001` → *“RUC ya registrado”*.
* El Gerente entra a `/app/categorias` y ve *“No tiene permisos para acceder a este módulo”*; no ve
  formularios de registro y si envía uno por URL recibe 403 (RF-SIS-06 / RNF-01).
