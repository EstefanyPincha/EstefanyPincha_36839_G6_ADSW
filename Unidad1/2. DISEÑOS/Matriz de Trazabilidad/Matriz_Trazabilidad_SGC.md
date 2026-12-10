# Matriz de trazabilidad del SGC «Trofeos Sánchez»

Relaciona cada requisito del SRS con su historia de Jira, los diagramas de diseño, el patrón de diseño aplicado y el código de la versión SGC “Trofeos Sanchez” _v1.

- **Fuente de requisitos:** SRS_SGC_TrofeosSanchez (Solución 1, Corrección 8).
- **Fuente de estado:** Jira, proyecto SCRUM, tablero `36839_G6_TrofeoSanchez`, consultado el 10/12/2026.
- **Regla del código:** la v1 implementa 19 de las 43 historias (columna «Implementado v1»). En Jira esas historias, y RF-PROV-02, están *En curso*: no se marcan *Finalizado* para que sigan visibles en el tablero. Las demás están *Por hacer*. Los diagramas 1.2, 1.3 y 1.5 cubren todos los requisitos.
- El diseño de arquitectura (1.1) está **pendiente** de solicitud por la docente y no forma parte de esta matriz.

| Requisito | Nombre (SRS) | Historia Jira | Sprint | Estado Jira | Caso de uso (1.2) | Clases (1.3) | Tablas ER (1.5) | Patrón (1.0) | Código v1 (3. CODIGO) | Implementado v1 |
|---|---|---|---|---|---|---|---|---|---|---|
| RF-SIS-01 | Iniciar Sesión | SCRUM-1 | Sprint 1 | En curso | N1 Administrar Sistema | Usuario, Rol, RegistroBitacora | Usuario, Rol, RegistroBitacora | State | LoginServlet, AutenticacionServicio, estado/* | Sí |
| RF-SIS-02 | Cerrar Sesión | SCRUM-2 | Sprint 1 | En curso | N1 Administrar Sistema | Usuario, RegistroBitacora | RegistroBitacora | — | LogoutServlet, OyenteSesion | Sí |
| RF-SIS-03 | Restablecer Contraseña | SCRUM-7 | Sprint 1 | Por hacer | N1 Administrar Sistema | Usuario, TokenRestablecimiento | Usuario, TokenRestablecimiento | — | — | No |
| RF-SIS-04 | Gestionar Perfil | SCRUM-22 | Sprint 2 | Por hacer | N1 Administrar Sistema | Usuario | Usuario | — | — | No |
| RF-SIS-05 | Gestionar Usuarios | SCRUM-8 | Sprint 2 | En curso | N1 Administrar Sistema | Usuario, Rol | Usuario, Rol | — | UsuarioServlet, UsuarioServicio, UsuarioDAO | Sí |
| RF-SIS-06 | Validar Rol | SCRUM-23 | Sprint 2 | En curso | N1 Administrar Sistema | Usuario, Rol | Rol | — | FiltroSeguridad, Rol, Modulo | Sí |
| RF-FAC-01 | Registrar Factura | SCRUM-16 | Sprint 6 | En curso | N2 Gestionar Facturas | Factura, DetalleFactura, EstadoFactura, Proveedor, Producto | Factura, DetalleFactura | Mediator | FacturaServlet, FacturaServicio, FacturaDAO | Sí |
| RF-FAC-02 | Modificar Factura | SCRUM-37 | Sprint 6 | En curso | N2 Gestionar Facturas | Factura, DetalleFactura, EstadoFactura, Proveedor, Producto | Factura, DetalleFactura | Mediator | FacturaServlet, FacturaServicio | Sí |
| RF-FAC-03 | Aplicar Filtros de Factura | SCRUM-39 | Sprint 6 | En curso | N2 Gestionar Facturas | Factura, DetalleFactura, EstadoFactura, Proveedor, Producto | Factura, DetalleFactura | Iterator | FacturaServlet, iterador/* | Sí |
| RF-FAC-04 | Visualizar Panel de Control de Facturas | SCRUM-40 | Sprint 6 | En curso | N2 Gestionar Facturas | Factura, DetalleFactura, EstadoFactura, Proveedor, Producto | Factura, DetalleFactura | Iterator | InicioServlet, ResumenFacturas | Sí |
| RF-PROV-01 | Registrar Proveedor | SCRUM-13 | Sprint 4 | En curso | N2 Gestionar Proveedores | Proveedor, Categoria | Proveedor | Mediator | ProveedorServlet, ProveedorServicio, Validador (RUC) | Sí |
| RF-PROV-02 | Modificar Proveedor | SCRUM-14 | Sprint 4 | En curso | N2 Gestionar Proveedores | Proveedor, Categoria | Proveedor | — | — | No |
| RF-PROV-03 | Aplicar Filtros de Proveedor | SCRUM-35 | Sprint 4 | Por hacer | N2 Gestionar Proveedores | Proveedor, Categoria | Proveedor | — | — | No |
| RF-PROV-04 | Visualizar Panel de Control de Proveedores | SCRUM-30 | Sprint 4 | Por hacer | N2 Gestionar Proveedores | Proveedor, Categoria | Proveedor | — | — | No |
| RF-PROV-05 | Inactivar Proveedor | SCRUM-36 | Sprint 4 | Por hacer | N2 Gestionar Proveedores | Proveedor, Categoria | Proveedor | — | — | No |
| RF-PAG-01 | Registrar Condición de Pago | SCRUM-38 | Sprint 7 | En curso | N2 Gestionar Pagos | Pago, FormaPago, Factura | Pago, Factura | Mediator, Iterator | PagoServlet, PagoServicio, PagoDAO | Sí |
| RF-PAG-02 | Aplicar Filtros de Pago | SCRUM-17 | Sprint 7 | En curso | N2 Gestionar Pagos | Pago, FormaPago, Factura | Pago, Factura | — | PagoServlet, PagoDAO | Sí |
| RF-PAG-03 | Visualizar Panel de Control de Pagos | SCRUM-18 | Sprint 7 | En curso | N2 Gestionar Pagos | Pago, FormaPago, Factura | Pago, Factura | Iterator | PagoServlet, ResumenPagos | Sí |
| RF-PAG-04 | Recibir Notificación de Vencimiento | SCRUM-41 | Sprint 7 | Por hacer | N2 Gestionar Pagos | Notificacion, Factura, Usuario | Notificacion | — | — | No |
| RF-PROD-01 | Registrar Producto | SCRUM-33 | Sprint 5 | En curso | N2 Gestionar Productos | Producto, Categoria | Producto | Mediator | ProductoServlet, ProductoServicio, ProductoDAO | Sí |
| RF-PROD-02 | Modificar Producto | SCRUM-34 | Sprint 5 | Por hacer | N2 Gestionar Productos | Producto, Categoria | Producto | — | — | No |
| RF-PROD-03 | Aplicar Filtros de Producto | SCRUM-28 | Sprint 5 | Por hacer | N2 Gestionar Productos | Producto, Categoria | Producto | — | — | No |
| RF-PROD-04 | Visualizar Panel de Control de Productos | SCRUM-29 | Sprint 5 | Por hacer | N2 Gestionar Productos | Producto, Categoria | Producto | — | — | No |
| RF-PROD-05 | Inactivar Producto | SCRUM-12 | Sprint 5 | Por hacer | N2 Gestionar Productos | Producto, Categoria | Producto | — | — | No |
| RF-REP-02 | Exportar Reporte de Facturas | SCRUM-42 | Sprint 8 | Por hacer | N1 Exportar Reportes | Reporte y subclases, FiltroConsulta, TipoReporte, FormatoReporte | (consulta de tablas existentes) | — | — | No |
| RF-REP-03 | Exportar Reporte de Pagos | SCRUM-43 | Sprint 8 | Por hacer | N1 Exportar Reportes | Reporte y subclases, FiltroConsulta, TipoReporte, FormatoReporte | (consulta de tablas existentes) | — | — | No |
| RF-REP-04 | Exportar Reporte de Proveedores | SCRUM-19 | Sprint 9 | Por hacer | N1 Exportar Reportes | Reporte y subclases, FiltroConsulta, TipoReporte, FormatoReporte | (consulta de tablas existentes) | — | — | No |
| RF-REP-05 | Exportar Reporte | SCRUM-20 | Sprint 9 | Por hacer | N1 Exportar Reportes | Reporte y subclases, FiltroConsulta, TipoReporte, FormatoReporte | (consulta de tablas existentes) | — | — | No |
| RF-REP-06 | Exportar Reporte de Productos | SCRUM-46 | Sprint 9 | Por hacer | N1 Exportar Reportes | Reporte y subclases, FiltroConsulta, TipoReporte, FormatoReporte | (consulta de tablas existentes) | — | — | No |
| RF-CAT-01 | Registrar Categoría | SCRUM-26 | Sprint 3 | En curso | N2 Gestionar Categoría | Categoria | Categoria | Mediator | CategoriaServlet, CategoriaServicio, CategoriaDAO | Sí |
| RF-CAT-02 | Modificar Categoría | SCRUM-27 | Sprint 3 | Por hacer | N2 Gestionar Categoría | Categoria | Categoria | — | — | No |
| RF-CAT-03 | Aplicar Filtros de Categoría | SCRUM-31 | Sprint 3 | En curso | N2 Gestionar Categoría | Categoria | Categoria | — | CategoriaServlet, CategoriaDAO | Sí |
| RF-CAT-04 | Visualizar Panel de Control de Categorías | SCRUM-32 | Sprint 3 | Por hacer | N2 Gestionar Categoría | Categoria | Categoria | — | — | No |
| RF-CAT-05 | Inactivar Categoría | SCRUM-10 | Sprint 3 | Por hacer | N2 Gestionar Categoría | Categoria | Categoria | — | — | No |
| RF-CAT-06 | Eliminar Categoría | SCRUM-11 | Sprint 3 | Por hacer | N2 Gestionar Categoría | Categoria | Categoria | — | — | No |
| RNF-01 | Control de acceso por roles | SCRUM-24 | Sprint 2 | En curso | N1 Administrar Sistema (Validar Rol) | Usuario, Rol | Rol | — | FiltroSeguridad | Sí |
| RNF-02 | Seguridad de credenciales | SCRUM-9 | Sprint 1 | En curso | N1 Administrar Sistema (Verificar Credenciales) | Usuario | Usuario | State | AutenticacionServicio (jBCrypt) | Sí |
| RNF-03 | Usabilidad | SCRUM-44 | Sprint 10 | Por hacer | Transversal | — | — | — | — | No |
| RNF-04 | Disponibilidad y tiempo de respuesta | SCRUM-47 | Sprint 10 | Por hacer | Transversal | — | — | — | — | No |
| RNF-05 | Integridad de datos | SCRUM-21 | Sprint 6 | En curso | Transversal | Factura, Pago | Factura, Pago (claves y restricciones) | — | ServicioBase (transacciones), Validador | Sí |
| RNF-06 | Compatibilidad | SCRUM-45 | Sprint 10 | Por hacer | Transversal | — | — | — | — | No |
| RNF-07 | Trazabilidad y auditoría | SCRUM-15 | Sprint 2 | En curso | N1 Administrar Sistema (Registrar en Bitácora) | RegistroBitacora | RegistroBitacora | Mediator | mediador/*, BitacoraServicio, BitacoraDAO | Sí |
| RNF-08 | Protección de credenciales y sesiones | SCRUM-25 | Sprint 1 | Por hacer | N1 Administrar Sistema (Cerrar Sesión por inactividad) | Usuario, RegistroBitacora | RegistroBitacora | — | — | No |

## Resumen

| Módulo | Requisitos | Implementados en la v1 |
|---|---|---|
| Administrar Sistema (SIS) | 6 | 4 |
| Facturas (FAC) | 4 | 4 |
| Proveedores (PROV) | 5 | 1 |
| Pagos (PAG) | 4 | 3 |
| Productos (PROD) | 5 | 1 |
| Reportes (REP) | 5 | 0 |
| Categorías (CAT) | 6 | 2 |
| No funcionales (RNF) | 8 | 4 |
| **Total** | **43** | **19** |

## Observaciones

- **RF-PROV-02** está *En curso* en Jira, pero todavía no está en la v1; no se cuenta como implementado.
- **RNF-08** está *Por hacer* en Jira, aunque la v1 ya incluye el cierre por 30 min de inactividad (heredado de RF-SIS-02).
- **RF-SIS-04** está *Por hacer*; la v1 solo tiene la validación de correo en `Validador`.
- Las tablas `TokenRestablecimiento` y `Notificacion` existen en el diagrama ER (1.5) pero no en `SGC_Nivel0.sql`, porque RF-SIS-03 y RF-PAG-04 todavía no están implementados.
