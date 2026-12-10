# 1.0 Patrones de diseño – SGC "Trofeos Sánchez"

Justificación de los patrones de diseño usados en la implementación del Nivel 0 del
Sistema de Gestión de Compras (Java web MVC + SQL Server), sobre el alcance finalizado
en Jira (proyecto SCRUM) al 09/12/2026.

En una primera versión se habían usado **Singleton** (conexión a la BD) y **Strategy**
(exportación de reportes). Se reemplazaron por **State**, **Mediator** e **Iterator**
porque resuelven problemas reales de los requisitos ya finalizados, mientras que la
exportación de reportes todavía no forma parte del alcance del sprint.

## Resumen

| Patrón de diseño | Caso de uso de Nivel 0 donde se usó | Aplicación técnica |
|---|---|---|
| **State** (comportamiento) | Administrar Sistema → Iniciar Sesión (RF-SIS-01) | `ContextoAutenticacion` delega cada intento de ingreso en el estado actual de la cuenta: `EstadoActiva`, `EstadoBloqueada`, `EstadoInactiva`, `EstadoSinCuenta` (interfaz `EstadoCuenta`). |
| **Mediator** (comportamiento) | Administrar Sistema y Gestionar Compras (comunicación entre módulos, bitácora RNF-07) | `MediadorSGC` / `MediadorSGCConcreto` coordinan a los servicios, que heredan de `Colega` y se comunican mediante eventos (`Evento`). |
| **Iterator** (comportamiento) | Gestionar Compras → Facturas (RF-FAC-03, RF-FAC-04) y Pagos (RF-PAG-01, RF-PAG-03) | `ColeccionFacturas` (agregado) crea `IteradorSecuencial` e `IteradorFiltrado`; `ResumenFacturas` calcula totales recorriendo con el iterador. |

## ¿Por qué State? – Iniciar sesión (RF-SIS-01)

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

**Beneficios.** Las transiciones del RF-SIS-01 quedan explícitas, cada estado se prueba
por separado y un estado nuevo (por ejemplo, "contraseña expirada") se agrega sin
modificar los existentes (principio abierto/cerrado).

## ¿Por qué Mediator? – Desacoplar los módulos

**Problema.** Los módulos dependen unos de otros: un pago necesita el saldo de su factura;
una factura no puede modificarse si ya tiene pagos; al registrar una factura se valida que
el proveedor, los productos y las categorías estén activos; y **toda** acción debe quedar
en la bitácora (RNF-07). Si cada servicio llamara directamente a los demás se formaría una
red de dependencias cruzadas (muchos a muchos).

**Solución.** Los servicios (`AutenticacionServicio`, `UsuarioServicio`, `BitacoraServicio`,
`CategoriaServicio`, `ProveedorServicio`, `ProductoServicio`, `FacturaServicio`,
`PagoServicio`) son **colegas**: heredan de `Colega` y solo conocen al `MediadorSGC`.
`MediadorSGCConcreto` resuelve las consultas entre módulos (`saldoFacturaBloqueada`,
`pagosDeFactura`, `proveedorActivo`, `productoActivo`, `categoriaActiva`,
`consultarFacturas`, `facturasPorPagar`) y recibe cada `Evento` para auditarlo en la
bitácora. `InicializadorAplicacion` construye el mediador al arrancar la aplicación y los
servlets lo obtienen del contexto.

**Beneficios.** Las dependencias pasan de muchos a muchos a "uno a muchos"; la auditoría
queda centralizada en un único punto; y un módulo nuevo (por ejemplo, Reportes) se integra
registrándose en el mediador sin tocar los demás servicios.

## ¿Por qué Iterator? – Recorrer facturas

**Problema.** Las facturas se recorren de varias formas: todas, por estado (filtro
RF-FAC-03), solo las que tienen saldo (facturas por pagar, RF-PAG-01) y las vencidas
(paneles RF-FAC-04 y RF-PAG-03, y la página de inicio). Repetir bucles con condiciones en
cada servlet o JSP duplica lógica y expone la lista interna.

**Solución.** `ColeccionFacturas` es el agregado (`AgregadoFacturas`) y ofrece
`crearIterador()`, `crearIteradorPorEstado()`, `crearIteradorConSaldo()` y
`crearIteradorVencidas()`. Los iteradores (`IteradorSecuencial`, `IteradorFiltrado` con un
`Predicate`) implementan `IteradorFacturas` (`tieneSiguiente`, `siguiente`, `reiniciar`).
`ResumenFacturas.calcular(iterador)` obtiene el número de facturas, el total y el saldo
pendiente recorriendo cualquier iterador.

**Beneficios.** El cliente no conoce la estructura interna de la colección, el mismo
cálculo del resumen sirve para cualquier recorrido y un recorrido nuevo (por ejemplo,
"por proveedor") se agrega sin modificar a quienes lo consumen.

## Ubicación en el código

```
src/main/java/ec/trofeossanchez/sgc/
├── estado/    EstadoCuenta, ContextoAutenticacion, EstadoActiva, EstadoBloqueada,
│              EstadoInactiva, EstadoSinCuenta                       → State
├── mediador/  MediadorSGC, MediadorSGCConcreto, Colega, Evento      → Mediator
├── iterador/  IteradorFacturas, AgregadoFacturas, ColeccionFacturas,
│              IteradorSecuencial, IteradorFiltrado, ResumenFacturas → Iterator
└── servicio/  ServicioBase (extends Colega) y los servicios de cada módulo
```

## Documentación por patrón

Cada patrón está en su propia carpeta, con su justificación, la trazabilidad con el SRS, el código PlantUML y el diagrama obtenido:

| Carpeta | Contenido | Requisitos | Historias Jira |
|---|---|---|---|
| [State](State/) | `Patron_State_SGC.pdf`, `Patron_State_Clases.puml/.png`, `Patron_State_Estados.puml/.png` | RF-SIS-01, RNF-02, RNF-07 | SCRUM-1, SCRUM-9, SCRUM-15 |
| [Mediator](Mediator/) | `Patron_Mediator_SGC.pdf`, `Patron_Mediator.puml/.png` | RNF-07, RF-FAC-01/02, RF-PAG-01, RF-PROV-01, RF-PROD-01, RF-CAT-01 | SCRUM-15, 16, 37, 38, 13, 33, 26 |
| [Iterator](Iterator/) | `Patron_Iterator_SGC.pdf`, `Patron_Iterator.puml/.png` | RF-FAC-03/04, RF-PAG-01/03 | SCRUM-39, 40, 38, 18 |

Cada PDF incluye: descripción, trazabilidad con el SRS y Jira, justificación (problema, solución, beneficios y limitaciones), aplicación técnica, conclusiones y recomendaciones, código PlantUML y diagrama. La relación completa requisito → Jira → diseño → código está en la [Matriz de Trazabilidad](../Matriz%20de%20Trazabilidad/).
