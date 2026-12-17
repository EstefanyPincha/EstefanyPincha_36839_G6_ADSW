# 1.0 Patrones de diseño – SGC "Trofeos Sánchez"

Justificación de los patrones de diseño usados en la implementación del Nivel 0 del
Sistema de Gestión de Compras (Java web MVC + SQL Server), sobre el alcance implementado
según Jira (proyecto SCRUM) al 17/12/2026 (Sprints 1 a 7). **Versión 2.0 de los diagramas.**

En una primera versión se habían usado **Singleton** (conexión a la BD) y **Strategy**
(exportación de reportes). Se reemplazaron por **State**, **Mediator** e **Iterator**
porque resuelven problemas reales de los requisitos ya finalizados, mientras que la
exportación de reportes todavía no forma parte del alcance del sprint.

## Resumen

| Patrón de diseño | Caso de uso de Nivel 0 donde se usó | Aplicación técnica |
|---|---|---|
| **State** (comportamiento) | Administrar Sistema → Iniciar Sesión (RF-SIS-01) y Restablecer Contraseña (RF-SIS-03) | `ContextoAutenticacion` delega cada intento de ingreso en el estado de la cuenta (`EstadoActiva`, `EstadoBloqueada`, `EstadoInactiva`, `EstadoSinCuenta`). `ContextoRestablecimiento` delega en el estado del enlace (`EnlaceVigente`, `EnlaceExpirado`, `EnlaceUsado`, `EnlaceInexistente`). |
| **Mediator** (comportamiento) | Administrar Sistema y Gestionar Compras (comunicación entre módulos, bitácora RNF-07) | `MediadorSGC` / `MediadorSGCConcreto` coordinan a los 10 servicios, que heredan de `Colega` y se comunican mediante eventos (`Evento`) y consultas entre módulos (bajas, saldos, correos). |
| **Iterator** (comportamiento) | Gestionar Compras → paneles y filtros de Categorías, Proveedores, Productos, Facturas y Pagos (RF-CAT-04, RF-PROV-04/05, RF-PROD-04, RF-FAC-03/04, RF-PAG-01/03) | Iterador genérico `Iterador<T>`: `Coleccion<T>` crea `IteradorSecuencial<T>` e `IteradorFiltrado<T>`; las colecciones de cada módulo y las clases `Resumen*` calculan los paneles recorriendo con el iterador. |

## ¿Por qué State? – Iniciar sesión (RF-SIS-01) y enlace de restablecimiento (RF-SIS-03)

**Problema.** El inicio de sesión no responde siempre igual: depende de si la cuenta
existe, si está activa, inactiva o bloqueada. El SRS exige bloquear la cuenta durante
15 minutos al 5.º intento fallido y desbloquearla automáticamente al cumplirse ese tiempo.
Resolverlo con `if/else` en el servlet genera una cadena de condicionales difícil de
probar y de extender.

**Solución.** Cada situación de la cuenta es una clase que implementa `EstadoCuenta`.
El contexto (`ContextoAutenticacion`, con `MAX_INTENTOS = 5` y `MINUTOS_BLOQUEO = 15`)
solo delega en el estado actual, y es el estado quien decide si permite el ingreso y a
qué estado pasa la cuenta.

```
EstadoActiva ──(5.º intento fallido)──► EstadoBloqueada
EstadoBloqueada ──(pasan 15 min)──────► EstadoActiva
EstadoInactiva  → rechaza siempre (cuenta deshabilitada por el administrador)
EstadoSinCuenta → rechaza con mensaje genérico (no revela si el usuario existe)
```

El mismo esquema se usa para el enlace de restablecimiento de contraseña: `ContextoRestablecimiento`
(`MINUTOS_VALIDEZ = 30`) delega en `EstadoEnlace`. Solo `EnlaceVigente` permite cambiar la
contraseña y, al hacerlo, pasa a `EnlaceUsado`; `EnlaceExpirado`, `EnlaceUsado` y
`EnlaceInexistente` heredan de `EnlaceRechazado` y solo cambian el mensaje.

```
EnlaceVigente ──(contraseña cambiada)──► EnlaceUsado
EnlaceExpirado    → pasaron 30 minutos
EnlaceInexistente → token desconocido
```

**Beneficios.** Las transiciones del RF-SIS-01 y del RF-SIS-03 quedan explícitas, cada estado se prueba
por separado y un estado nuevo (por ejemplo, "contraseña expirada") se agrega sin
modificar los existentes (principio abierto/cerrado).

## ¿Por qué Mediator? – Desacoplar los módulos

**Problema.** Los módulos dependen unos de otros: un pago necesita el saldo de su factura;
una factura no puede modificarse si ya tiene pagos; al registrar una factura se valida que
el proveedor, los productos y las categorías estén activos; una categoría con proveedores o
productos asociados, un proveedor con saldo pendiente o un producto ya facturado no se pueden
dar de baja; el restablecimiento de contraseña envía correos; y **toda** acción debe quedar
en la bitácora (RNF-07). Si cada servicio llamara directamente a los demás se formaría una
red de dependencias cruzadas (muchos a muchos).

**Solución.** Los servicios (`AutenticacionServicio`, `RestablecimientoServicio`,
`CorreoServicio`, `UsuarioServicio`, `BitacoraServicio`,
`CategoriaServicio`, `ProveedorServicio`, `ProductoServicio`, `FacturaServicio`,
`PagoServicio`) son **colegas**: heredan de `Colega` y solo conocen al `MediadorSGC`.
`MediadorSGCConcreto` resuelve las consultas entre módulos (`saldoFacturaBloqueada`,
`pagosDeFactura`, `proveedorActivo`, `productoActivo`, `categoriaActiva`,
`consultarFacturas`, `facturasPorPagar`, `proveedoresDeCategoria`, `productosDeCategoria`,
`proveedorConSaldoPendiente`, `productoFacturado`, `enviarEnlaceRestablecimiento`) y recibe
cada `Evento` para auditarlo en la bitácora; ante `CLAVE_RESTABLECIDA` también pide a
`CorreoServicio` el correo de confirmación. `InicializadorAplicacion` construye el mediador al arrancar la aplicación y los
servlets lo obtienen del contexto.

**Beneficios.** Las dependencias pasan de muchos a muchos a "uno a muchos"; la auditoría
queda centralizada en un único punto; y un módulo nuevo (por ejemplo, Reportes) se integra
registrándose en el mediador sin tocar los demás servicios.

## ¿Por qué Iterator? – Recorrer las colecciones de los paneles

**Problema.** Los registros se recorren de varias formas: las facturas todas, por estado
(filtro RF-FAC-03), con saldo (RF-PAG-01 y validación de RF-PROV-05) o vencidas (RF-PAG-03);
las categorías y los proveedores, activos e inactivos (RF-CAT-04, RF-PROV-04); los
productos, por categoría (RF-PROD-04). Repetir bucles con condiciones en cada servlet o
JSP duplica lógica y expone la lista interna.

**Solución.** El iterador es genérico. `Coleccion<T>` implementa `Agregado<T>` y crea un
`IteradorSecuencial<T>` o un `IteradorFiltrado<T>` (con un `Predicate`), ambos de la
interfaz `Iterador<T>` (`tieneSiguiente`, `siguiente`, `reiniciar`). `ColeccionFacturas`,
`ColeccionCategorias`, `ColeccionProveedores` y `ColeccionProductos` agregan sus recorridos
del negocio, y `ResumenFacturas`, `ResumenCategorias`, `ResumenProveedores` y
`ResumenProductos` calculan cada panel recorriendo con el iterador (`ConteoPanel` guarda
cada barra).

**Beneficios.** El cliente no conoce la estructura interna de la colección, el mismo
iterador sirve para los cuatro módulos y un recorrido nuevo (por ejemplo, "por proveedor")
se agrega sin modificar a quienes lo consumen.

## Ubicación en el código

```
src/main/java/ec/trofeossanchez/sgc/
├── estado/    EstadoCuenta, ContextoAutenticacion, EstadoActiva, EstadoBloqueada,
│              EstadoInactiva, EstadoSinCuenta; EstadoEnlace,
│              ContextoRestablecimiento, EnlaceVigente, EnlaceRechazado,
│              EnlaceExpirado, EnlaceUsado, EnlaceInexistente          → State
├── mediador/  MediadorSGC, MediadorSGCConcreto, Colega, Evento      → Mediator
├── iterador/  Iterador<T>, Agregado<T>, Coleccion<T>, IteradorSecuencial,
│              IteradorFiltrado, Coleccion{Facturas,Categorias,Proveedores,
│              Productos}, Resumen{...}, ConteoPanel                 → Iterator
└── servicio/  ServicioBase (extends Colega) y los servicios de cada módulo
```

## Documentación por patrón

Cada patrón está en su propia carpeta, con su justificación, la trazabilidad con el SRS, el código PlantUML y el diagrama obtenido:

| Carpeta | Contenido | Requisitos | Historias Jira |
|---|---|---|---|
| [State](State/) | `Patron_State_SGC.pdf`, `Patron_State_Clases.puml/.png`, `Patron_State_Estados.puml/.png`, `Patron_State_Enlace.puml/.png` | RF-SIS-01, RF-SIS-03, RNF-02, RNF-07, RNF-08 | SCRUM-1, 7, 9, 15, 25 |
| [Mediator](Mediator/) | `Patron_Mediator_SGC.pdf`, `Patron_Mediator.puml/.png` | RNF-07, RF-SIS-03/04, RF-CAT-01/02/05/06, RF-PROV-01/02/05, RF-PROD-01/02/05, RF-FAC-01/02, RF-PAG-01 | SCRUM-15, 7, 22, 26, 27, 10, 11, 13, 14, 36, 33, 34, 12, 16, 37, 38 |
| [Iterator](Iterator/) | `Patron_Iterator_SGC.pdf`, `Patron_Iterator.puml/.png` | RF-CAT-04, RF-PROV-04/05, RF-PROD-04, RF-FAC-03/04, RF-PAG-01/03 | SCRUM-32, 30, 36, 29, 39, 40, 38, 18 |

Cada PDF incluye: descripción, trazabilidad con el SRS y Jira, justificación (problema, solución, beneficios y limitaciones), aplicación técnica, conclusiones y recomendaciones, código PlantUML y diagrama. La relación completa requisito → Jira → diseño → código está en la [Matriz de Trazabilidad](../Matriz%20de%20Trazabilidad/).
