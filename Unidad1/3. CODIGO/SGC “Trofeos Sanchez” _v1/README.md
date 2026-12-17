# SGC · Trofeos Sánchez — Implementación según Jira (16/12/2026)

Aplicación web **Java (Jakarta EE 11) con arquitectura MVC** y base de datos **SQL Server**,
construida a partir de las carpetas *Casos de Uso*, *SRS* e *Interfaces*.

```
Codigo/
├── BaseDatos/SGC_Nivel0.sql          ← script de BD (tablas, vista, datos de prueba)
├── BaseDatos/SGC_Actualizacion_Sprint5.sql ← agrega la tabla nueva a una BD ya creada, sin borrar datos
└── SGC_TrofeosSanchez/               ← proyecto Maven (abrir en NetBeans)
    ├── pom.xml
    └── src/main/
        ├── java/ec/trofeossanchez/sgc/
        │   ├── mediador/     MEDIATOR: MediadorSGC, MediadorSGCConcreto, Colega, Evento
        │   ├── estado/       STATE (login): ContextoAutenticacion, EstadoActiva, EstadoBloqueada, EstadoInactiva, EstadoSinCuenta
        │   │                 STATE (enlace): ContextoRestablecimiento, EnlaceVigente, EnlaceUsado, EnlaceExpirado, EnlaceInexistente
        │   ├── iterador/     ITERATOR: Iterador<T>, Agregado<T>, Coleccion<T>, IteradorSecuencial, IteradorFiltrado;
        │   │                 Coleccion* y Resumen* de Facturas, Categorias, Proveedores y Productos
        │   ├── config/       ConexionBD, InicializadorAplicacion (arma el mediador), OyenteSesion
        │   ├── modelo/       Rol, Modulo, Usuario, Factura, DetalleFactura, Pago, Proveedor, Producto, Categoria...
        │   ├── dao/          Acceso a datos (JDBC + PreparedStatement)
        │   ├── servicio/     Reglas de negocio; cada servicio es un colega del mediador
        │   ├── controlador/  Servlets + FiltroSeguridad (Validar Rol)
        │   └── util/         Formato dd/mm/aaaa y moneda, almacén de archivos adjuntos
        ├── resources/db.properties
        └── webapp/  css, js, WEB-INF/web.xml, WEB-INF/vistas/*.jsp
```

## 1. Alcance: Jira al 16/12/2026

Se implementan **34 de las 43 historias** del tablero SCRUM: las de los Sprints 1 a 7, menos RF-PAG-04.

| Bloque | Implementado | Historias (Jira) |
|---|---|---|
| **Administrar Sistema** | Iniciar sesión con bcrypt (bloqueo de 15 min al 5.º intento) · Cerrar sesión (explícito y por 30 min de inactividad) · Restablecer contraseña con enlace de 30 min y un solo uso · Mi perfil · Gestionar usuarios · Validar rol · Bitácora, con todo intento fallido | RF-SIS-01 a 06 · RNF-01, 02, 05, 07, 08 |
| **Categorías** | Registrar, modificar, filtrar, panel, inactivar y eliminar | RF-CAT-01 a 06 |
| **Proveedores** | Registrar (RUC del SRI), modificar (RUC bloqueado), filtrar, panel, inactivar (sin saldo pendiente) | RF-PROV-01 a 05 |
| **Productos** | Registrar, modificar (código bloqueado), filtrar, panel por categoría, inactivar (sin facturas) | RF-PROD-01 a 05 |
| **Facturas** | Registrar con detalle y PDF opcional, modificar, filtrar, panel | RF-FAC-01 a 04 |
| **Pagos** | Registrar, filtrar, panel | RF-PAG-01 a 03 |

**Pendiente según el calendario:** notificación de vencimientos (RF-PAG-04, vence el 20/12/2026), reportes
(RF-REP-02 a 06, Sprints 8 y 9) y RNF-03, 04, 06 (Sprint 10). En Productos, el botón *Exportar* ya aparece
solo para el Gerente General, deshabilitado hasta el Sprint 9.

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

**State en el enlace de restablecimiento (RF-SIS-03):** `ContextoRestablecimiento` delega en el estado del enlace.
Solo `EnlaceVigente` permite cambiar la contraseña; al hacerlo pasa a `EnlaceUsado`. `EnlaceExpirado`
(30 min), `EnlaceUsado` y `EnlaceInexistente` siempre rechazan, cada uno con su mensaje.

### Patrón 2 — Iterator (listados y paneles, `iterador/`)
Los registros consultados se guardan en una `Coleccion<T>` (agregado) y **solo se recorren con iteradores**.

* `Iterador<T>`: interfaz (`tieneSiguiente`, `siguiente`, `reiniciar`).
* `IteradorSecuencial<T>` recorre todo; `IteradorFiltrado<T>` entrega solo lo que cumple una condición.
* `ColeccionFacturas`: `crearIteradorPorEstado`, `crearIteradorConSaldo`, `crearIteradorVencidas`.
* `ColeccionCategorias` y `ColeccionProveedores`: iteradores de activos y de inactivos. `ColeccionProductos`: secuencial.
* `ResumenFacturas`, `ResumenCategorias`, `ResumenProveedores` y `ResumenProductos` calculan los paneles
  (RF-FAC-04, RF-CAT-04, RF-PROV-04, RF-PROD-04) recorriendo esos iteradores.
* La vista recorre con `<c:forEach items="${coleccion.recorrido}">`.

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
* **Bajas (RF-CAT-05/06, RF-PROV-05, RF-PROD-05):** Categorías pregunta al mediador si hay proveedores o
  productos asociados; Proveedores, si hay saldo pendiente; Productos, si alguna factura lo usa.
* **Correo:** `RestablecimientoServicio` pide el envío al mediador y, ante `CLAVE_RESTABLECIDA`, el mediador
  audita y ordena a `CorreoServicio` la confirmación.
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
   Si ya tiene la base y quiere conservar los datos, ejecute en su lugar `SGC_Actualizacion_Sprint5.sql`.
2. **Credenciales:** la app usa el login SQL local `sgc_app` (solo lectura/escritura sobre
   `SGC_TrofeosSanchez`); su clave de prueba está en `src/main/resources/db.properties`.
   En otra PC: crear el login (ver comentario al final del script SQL) o cambiar
   `db.usuario` / `db.clave`, o definir las variables de entorno
   `SGC_DB_USUARIO` y `SGC_DB_CLAVE`. SQL Server debe tener la autenticación mixta y TCP 1433 habilitados.
3. **NetBeans:** *File → Open Project* → `SGC_TrofeosSanchez`. Hacer *Clean and Build*
   (Maven descarga `jbcrypt` y `mssql-jdbc` la primera vez).
4. *Properties → Run →* servidor **Payara Server** → *Run*. Abrir
   `http://localhost:8080/SGC_TrofeosSanchez/`.

### Desde la terminal (Visual Studio Code)

En lugar de los pasos 3 y 4 se puede compilar y desplegar desde la terminal de VS Code
(*Terminal → Nueva terminal*, PowerShell). Las rutas son de ejemplo: cámbielas por las de su PC.
Si Maven no está en el PATH, use el que trae NetBeans (`<NetBeans>\java\maven\bin\mvn.cmd`).

1. Entrar a la carpeta del proyecto Maven:
   ```powershell
   cd "<ruta del repositorio>\Unidad1\3. CODIGO\SGC “Trofeos Sanchez” _v1\SGC_TrofeosSanchez"
   ```
2. Indicar el JDK, en cada terminal nueva:
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21"; $env:AS_JAVA = $env:JAVA_HOME
   ```
3. Compilar y generar el WAR (debe terminar en `BUILD SUCCESS` y dejar `target\SGC_TrofeosSanchez.war`):
   ```powershell
   & "C:\Program Files\NetBeans-25\netbeans\java\maven\bin\mvn.cmd" clean package
   ```
4. Iniciar Payara, solo si no está corriendo:
   ```powershell
   & "C:\payara\payara7\bin\asadmin.bat" start-domain
   ```
5. Desplegar, o reemplazar la versión ya desplegada:
   ```powershell
   & "C:\payara\payara7\bin\asadmin.bat" deploy --force=true --name SGC_TrofeosSanchez --contextroot SGC_TrofeosSanchez target\SGC_TrofeosSanchez.war
   ```
6. Abrir la aplicación:
   ```powershell
   Start-Process "http://localhost:8080/SGC_TrofeosSanchez/"
   ```
7. Para apagar Payara al terminar:
   ```powershell
   & "C:\payara\payara7\bin\asadmin.bat" stop-domain
   ```

**Si no conecta con la base de datos:** el servicio de SQL Server debe estar encendido, con autenticación
mixta y TCP 1433; el login `sgc_app` debe existir (paso 2). En una base creada con una versión anterior,
ejecute `SGC_Actualizacion_Sprint5.sql` en SSMS. El detalle del error queda en
`C:\payara\payara7\glassfish\domains\domain1\logs\server.log`. En SSMS, la base es `SGC_TrofeosSanchez`
(servidor `localhost`).

**Correo (RF-SIS-03):** para enviar correos reales defina las variables de entorno `SGC_CORREO_SERVIDOR`,
`SGC_CORREO_PUERTO`, `SGC_CORREO_USUARIO`, `SGC_CORREO_CLAVE` y `SGC_CORREO_REMITENTE` (en Gmail, una contraseña de
aplicación) y reinicie Payara. Sin servidor, cada mensaje se guarda como texto en
`<carpeta del usuario>/SGC_TrofeosSanchez/archivos/correos-prueba`; de ahí se copia el enlace para probar.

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
* **Restablecer contraseña:** en el login, *¿Olvidó su contraseña?*; el enlace sirve una vez y por 30 minutos.
* **Bajas:** inactivar una categoría con productos activos, un proveedor con saldo o un producto facturado muestra
  el mensaje de bloqueo del SRS; eliminar una categoría pide confirmación y queda en la bitácora.
