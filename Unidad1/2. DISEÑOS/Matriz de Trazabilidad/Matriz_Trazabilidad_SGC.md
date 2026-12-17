# Matriz de trazabilidad del SGC «Trofeos Sánchez»

Relaciona cada requisito del SRS con su historia de Jira, los diagramas de diseño, el patrón de diseño aplicado y el código de la versión SGC “Trofeos Sanchez” _v1.

- **Fuente de requisitos:** SRS_SGC_TrofeosSanchez (Solución 1, Corrección 8).
- **Fuente de estado:** Jira, proyecto SCRUM, tablero `36839_G6_TrofeoSanchez`, consultado el 10/12/2026.
- **Regla del código:** la v1 implementa 34 de las 43 historias (columna «Implementado v1»). En Jira, las historias implementadas se llevan *En curso*, no *Finalizado*, para que sigan visibles en el tablero. Los diagramas 1.2, 1.3 y 1.5 cubren todos los requisitos.
- El diseño de arquitectura (1.1) está **pendiente** de solicitud por la docente y no forma parte de esta matriz.

| Requisito | Nombre (SRS) | Historia Jira | Sprint | Estado Jira | Caso de uso (1.2) | Clases (1.3) | Tablas ER (1.5) | Patrón (1.0) | Código v1 (3. CODIGO) | Implementado v1 |
|---|---|---|---|---|---|---|---|---|---|---|
| RF-SIS-01 | Iniciar Sesión | SCRUM-1 | Sprint 1 | En curso | N1 Administrar Sistema | Usuario, Rol, RegistroBitacora | Usuario, Rol, RegistroBitacora | State | LoginServlet, AutenticacionServicio, estado/* | Sí |
| RF-SIS-02 | Cerrar Sesión | SCRUM-2 | Sprint 1 | En curso | N1 Administrar Sistema | Usuario, RegistroBitacora | RegistroBitacora | — | LogoutServlet, OyenteSesion | Sí |
| RF-SIS-03 | Restablecer Contraseña | SCRUM-7 | Sprint 1 | Por hacer | N1 Administrar Sistema | Usuario, TokenRestablecimiento | Usuario, TokenRestablecimiento | State, Mediator | RestablecerServlet, RestablecimientoServicio, CorreoServicio, estado/Enlace* | Sí |
| RF-SIS-04 | Gestionar Perfil | SCRUM-22 | Sprint 2 | Por hacer | N1 Administrar Sistema | Usuario | Usuario | Mediator | PerfilServlet, UsuarioServicio | Sí |
| RF-SIS-05 | Gestionar Usuarios | SCRUM-8 | Sprint 2 | En curso | N1 Administrar Sistema | Usuario, Rol | Usuario, Rol | — | UsuarioServlet, UsuarioServicio, UsuarioDAO | Sí |
| RF-SIS-06 | Validar Rol | SCRUM-23 | Sprint 2 | En curso | N1 Administrar Sistema | Usuario, Rol | Rol | — | FiltroSeguridad, Rol, Modulo | Sí |
| RF-FAC-01 | Registrar Factura | SCRUM-16 | Sprint 6 | En curso | N2 Gestionar Facturas | Factura, DetalleFactura, EstadoFactura, Proveedor, Producto | Factura, DetalleFactura | Mediator | FacturaServlet, FacturaServicio, FacturaDAO | Sí |
| RF-FAC-02 | Modificar Factura | SCRUM-37 | Sprint 6 | En curso | N2 Gestionar Facturas | Factura, DetalleFactura, EstadoFactura, Proveedor, Producto | Factura, DetalleFactura | Mediator | FacturaServlet, FacturaServicio | Sí |
| RF-FAC-03 | Aplicar Filtros de Factura | SCRUM-39 | Sprint 6 | En curso | N2 Gestionar Facturas | Factura, DetalleFactura, EstadoFactura, Proveedor, Producto | Factura, DetalleFactura | Iterator | FacturaServlet, iterador/* | Sí |
| RF-FAC-04 | Visualizar Panel de Control de Facturas | SCRUM-40 | Sprint 6 | En curso | N2 Gestionar Facturas | Factura, DetalleFactura, EstadoFactura, Proveedor, Producto | Factura, DetalleFactura | Iterator | InicioServlet, ResumenFacturas | Sí |
| RF-PROV-01 | Registrar Proveedor | SCRUM-13 | Sprint 4 | En curso | N2 Gestionar Proveedores | Proveedor, Categoria | Proveedor | Mediator | ProveedorServlet, ProveedorServicio, Validador (RUC) | Sí |
| RF-PROV-02 | Modificar Proveedor | SCRUM-14 | Sprint 4 | En curso | N2 Gestionar Proveedores | Proveedor, Categoria | Proveedor | Mediator | ProveedorServlet, ProveedorServicio, ProveedorDAO | Sí |
| RF-PROV-03 | Aplicar Filtros de Proveedor | SCRUM-35 | Sprint 4 | Por hacer | N2 Gestionar Proveedores | Proveedor, Categoria | Proveedor | Mediator | ProveedorServlet, ProveedorDAO, FiltroConsulta | Sí |
| RF-PROV-04 | Visualizar Panel de Control de Proveedores | SCRUM-30 | Sprint 4 | Por hacer | N2 Gestionar Proveedores | Proveedor, Categoria | Proveedor | Iterator | ColeccionProveedores, ResumenProveedores | Sí |
| RF-PROV-05 | Inactivar Proveedor | SCRUM-36 | Sprint 4 | Por hacer | N2 Gestionar Proveedores | Proveedor, Categoria | Proveedor | Mediator, Iterator | ProveedorServicio, FacturaServicio | Sí |
| RF-PAG-01 | Registrar Condición de Pago | SCRUM-38 | Sprint 7 | En curso | N2 Gestionar Pagos | Pago, FormaPago, Factura | Pago, Factura | Mediator, Iterator | PagoServlet, PagoServicio, PagoDAO | Sí |
| RF-PAG-02 | Aplicar Filtros de Pago | SCRUM-17 | Sprint 7 | En curso | N2 Gestionar Pagos | Pago, FormaPago, Factura | Pago, Factura | — | PagoServlet, PagoDAO | Sí |
| RF-PAG-03 | Visualizar Panel de Control de Pagos | SCRUM-18 | Sprint 7 | En curso | N2 Gestionar Pagos | Pago, FormaPago, Factura | Pago, Factura | Iterator | PagoServlet, ResumenPagos | Sí |
| RF-PAG-04 | Recibir Notificación de Vencimiento | SCRUM-41 | Sprint 7 | Por hacer | N2 Gestionar Pagos | Notificacion, Factura, Usuario | Notificacion | — | — | No |
| RF-PROD-01 | Registrar Producto | SCRUM-33 | Sprint 5 | En curso | N2 Gestionar Productos | Producto, Categoria | Producto | Mediator | ProductoServlet, ProductoServicio, ProductoDAO | Sí |
| RF-PROD-02 | Modificar Producto | SCRUM-34 | Sprint 5 | Por hacer | N2 Gestionar Productos | Producto, Categoria | Producto | Mediator | ProductoServlet, ProductoServicio, ProductoDAO | Sí |
| RF-PROD-03 | Aplicar Filtros de Producto | SCRUM-28 | Sprint 5 | Por hacer | N2 Gestionar Productos | Producto, Categoria | Producto | Mediator | ProductoServlet, ProductoDAO, Rol (botón Exportar) | Sí |
| RF-PROD-04 | Visualizar Panel de Control de Productos | SCRUM-29 | Sprint 5 | Por hacer | N2 Gestionar Productos | Producto, Categoria | Producto | Iterator | ColeccionProductos, ResumenProductos | Sí |
| RF-PROD-05 | Inactivar Producto | SCRUM-12 | Sprint 5 | Por hacer | N2 Gestionar Productos | Producto, Categoria | Producto | Mediator | ProductoServicio, FacturaServicio | Sí |
| RF-REP-02 | Exportar Reporte de Facturas | SCRUM-42 | Sprint 8 | Por hacer | N1 Exportar Reportes | Reporte y subclases, FiltroConsulta, TipoReporte, FormatoReporte | (consulta de tablas existentes) | — | — | No |
| RF-REP-03 | Exportar Reporte de Pagos | SCRUM-43 | Sprint 8 | Por hacer | N1 Exportar Reportes | Reporte y subclases, FiltroConsulta, TipoReporte, FormatoReporte | (consulta de tablas existentes) | — | — | No |
| RF-REP-04 | Exportar Reporte de Proveedores | SCRUM-19 | Sprint 9 | Por hacer | N1 Exportar Reportes | Reporte y subclases, FiltroConsulta, TipoReporte, FormatoReporte | (consulta de tablas existentes) | — | — | No |
| RF-REP-05 | Exportar Reporte | SCRUM-20 | Sprint 9 | Por hacer | N1 Exportar Reportes | Reporte y subclases, FiltroConsulta, TipoReporte, FormatoReporte | (consulta de tablas existentes) | — | — | No |
| RF-REP-06 | Exportar Reporte de Productos | SCRUM-46 | Sprint 9 | Por hacer | N1 Exportar Reportes | Reporte y subclases, FiltroConsulta, TipoReporte, FormatoReporte | (consulta de tablas existentes) | — | — | No |
| RF-CAT-01 | Registrar Categoría | SCRUM-26 | Sprint 3 | En curso | N2 Gestionar Categoría | Categoria | Categoria | Mediator | CategoriaServlet, CategoriaServicio, CategoriaDAO | Sí |
| RF-CAT-02 | Modificar Categoría | SCRUM-27 | Sprint 3 | Por hacer | N2 Gestionar Categoría | Categoria | Categoria | Mediator | CategoriaServlet, CategoriaServicio, CategoriaDAO | Sí |
| RF-CAT-03 | Aplicar Filtros de Categoría | SCRUM-31 | Sprint 3 | En curso | N2 Gestionar Categoría | Categoria | Categoria | — | CategoriaServlet, CategoriaDAO | Sí |
| RF-CAT-04 | Visualizar Panel de Control de Categorías | SCRUM-32 | Sprint 3 | Por hacer | N2 Gestionar Categoría | Categoria | Categoria | Iterator | ColeccionCategorias, ResumenCategorias | Sí |
| RF-CAT-05 | Inactivar Categoría | SCRUM-10 | Sprint 3 | Por hacer | N2 Gestionar Categoría | Categoria | Categoria | Mediator | CategoriaServlet, CategoriaServicio, CategoriaDAO | Sí |
| RF-CAT-06 | Eliminar Categoría | SCRUM-11 | Sprint 3 | Por hacer | N2 Gestionar Categoría | Categoria | Categoria | Mediator | CategoriaServlet, CategoriaServicio, CategoriaDAO | Sí |
| RNF-01 | Control de acceso por roles | SCRUM-24 | Sprint 2 | En curso | N1 Administrar Sistema (Validar Rol) | Usuario, Rol | Rol | — | FiltroSeguridad | Sí |
| RNF-02 | Seguridad de credenciales | SCRUM-9 | Sprint 1 | En curso | N1 Administrar Sistema (Verificar Credenciales) | Usuario | Usuario | State | AutenticacionServicio (jBCrypt) | Sí |
| RNF-03 | Usabilidad | SCRUM-44 | Sprint 10 | Por hacer | Transversal | — | — | — | — | No |
| RNF-04 | Disponibilidad y tiempo de respuesta | SCRUM-47 | Sprint 10 | Por hacer | Transversal | — | — | — | — | No |
| RNF-05 | Integridad de datos | SCRUM-21 | Sprint 6 | En curso | Transversal | Factura, Pago | Factura, Pago (claves y restricciones) | — | ServicioBase (transacciones), Validador | Sí |
| RNF-06 | Compatibilidad | SCRUM-45 | Sprint 10 | Por hacer | Transversal | — | — | — | — | No |
| RNF-07 | Trazabilidad y auditoría | SCRUM-15 | Sprint 2 | En curso | N1 Administrar Sistema (Registrar en Bitácora) | RegistroBitacora | RegistroBitacora | Mediator | mediador/*, BitacoraServicio, BitacoraDAO | Sí |
| RNF-08 | Protección de credenciales y sesiones | SCRUM-25 | Sprint 1 | Por hacer | N1 Administrar Sistema (Cerrar Sesión por inactividad) | Usuario, RegistroBitacora | RegistroBitacora | State, Mediator | AutenticacionServicio, OyenteSesion, BitacoraServicio, web.xml | Sí |

## Resumen

| Módulo | Requisitos | Implementados en la v1 |
|---|---|---|
| Administrar Sistema (SIS) | 6 | 6 |
| Facturas (FAC) | 4 | 4 |
| Proveedores (PROV) | 5 | 5 |
| Pagos (PAG) | 4 | 3 |
| Productos (PROD) | 5 | 5 |
| Reportes (REP) | 5 | 0 |
| Categorías (CAT) | 6 | 6 |
| No funcionales (RNF) | 8 | 5 |
| **Total** | **43** | **34** |

## Observaciones

- Las 15 historias de los Sprints 1 a 5 agregadas el 16/12/2026 conservan en esta matriz el estado que tenían en Jira el 10/12/2026 (*Por hacer*, salvo RF-PROV-02 *En curso*): falta actualizarlas en el tablero.
- **RF-PROD-03**: el botón Exportar ya es visible solo para el Gerente General, pero está deshabilitado hasta implementar RF-REP-05 y RF-REP-06 (Sprint 9).
- **RF-PAG-04** (Sprint 7, vence el 20/12/2026) todavía no está implementado; por eso la tabla `Notificacion` está en el diagrama ER (1.5) y no en la base de datos.
- **RF-SIS-03**: la tabla `TokenRestablecimiento` ya está en `SGC_Nivel0.sql`. El envío real de correo requiere configurar un servidor SMTP.
- Los diagramas de 1.0 Patrones de diseño se actualizaron a la versión 2.0 (17/12/2026): Iterator genérico (`Iterador<T>`, `Agregado<T>`, `Coleccion<T>`), Mediator con 10 servicios y State con el enlace de restablecimiento (RF-SIS-03).
