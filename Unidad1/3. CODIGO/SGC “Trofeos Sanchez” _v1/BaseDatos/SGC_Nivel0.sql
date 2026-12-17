/* =====================================================================
   SGC - Trofeos Sánchez  |  Script de base de datos - NIVEL 0
   Motor: Microsoft SQL Server (probado en SQL Server 2025)
   Alcance: historias de Jira de los Sprints 1 a 7 (Administrar Sistema y Gestionar Compras)
   ---------------------------------------------------------------------
   * Las contraseñas NO se insertan aquí (RNF-02). Los usuarios iniciales
     los crea la aplicación al arrancar, con hash bcrypt (costo 10).
   * Script re-ejecutable: elimina y recrea la base SGC_TrofeosSanchez.
   ===================================================================== */
SET QUOTED_IDENTIFIER ON;   -- requerido por las columnas calculadas PERSISTED
SET ANSI_NULLS ON;
GO
USE master;
GO
IF DB_ID('SGC_TrofeosSanchez') IS NOT NULL
BEGIN
    ALTER DATABASE SGC_TrofeosSanchez SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE SGC_TrofeosSanchez;
END
GO
CREATE DATABASE SGC_TrofeosSanchez;
GO
USE SGC_TrofeosSanchez;
GO

/* ---------------------------------------------------------------------
   1. ADMINISTRAR SISTEMA (SIS)
   --------------------------------------------------------------------- */
CREATE TABLE dbo.Rol (
    id_rol      INT          NOT NULL PRIMARY KEY,
    codigo      VARCHAR(20)  NOT NULL UNIQUE,   -- coincide con el enum Rol de Java
    nombre      VARCHAR(50)  NOT NULL UNIQUE
);

CREATE TABLE dbo.Usuario (
    id_usuario          INT IDENTITY(1,1) PRIMARY KEY,
    nombre              VARCHAR(100) NOT NULL,
    usuario             VARCHAR(30)  NOT NULL,              -- identificador de acceso (único, no editable)
    correo              VARCHAR(120) NOT NULL,
    telefono            CHAR(10)     NULL,
    password_hash       CHAR(60)     NOT NULL,              -- bcrypt costo 10 (RNF-02)
    id_rol              INT          NOT NULL REFERENCES dbo.Rol(id_rol),
    activo              BIT          NOT NULL DEFAULT 1,    -- baja lógica (RF-SIS-05)
    fecha_creacion      DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    fecha_finalizacion  DATE         NULL,                  -- inactivación automática
    intentos_fallidos   INT          NOT NULL DEFAULT 0,    -- RF-SIS-01
    bloqueado_hasta     DATETIME2(0) NULL,                  -- bloqueo 15 min
    CONSTRAINT UQ_Usuario_usuario UNIQUE (usuario),
    CONSTRAINT UQ_Usuario_correo  UNIQUE (correo),
    CONSTRAINT CK_Usuario_telefono CHECK (telefono IS NULL OR telefono LIKE '0[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]')
);

-- Enlaces para restablecer la contraseña (RF-SIS-03 / RNF-02)
CREATE TABLE dbo.TokenRestablecimiento (
    id_token         INT IDENTITY(1,1) PRIMARY KEY,
    id_usuario       INT          NOT NULL REFERENCES dbo.Usuario(id_usuario),
    token            CHAR(64)     NOT NULL,              -- SHA-256 del token enviado por correo
    fecha_creacion   DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    fecha_expiracion DATETIME2(0) NOT NULL,              -- creación + 30 minutos
    usado            BIT          NOT NULL DEFAULT 0,    -- un solo uso
    CONSTRAINT UQ_TokenRestablecimiento_token UNIQUE (token)
);

-- Bitácora de auditoría (RNF-07 / RNF-08)
CREATE TABLE dbo.Bitacora (
    id_bitacora   BIGINT IDENTITY(1,1) PRIMARY KEY,
    id_usuario    INT          NULL REFERENCES dbo.Usuario(id_usuario),
    usuario_login VARCHAR(30)  NULL,
    fecha         DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),   -- precisión de segundos
    accion        VARCHAR(40)  NOT NULL,
    detalle       VARCHAR(400) NULL
);
CREATE INDEX IX_Bitacora_fecha ON dbo.Bitacora(fecha DESC);

/* ---------------------------------------------------------------------
   2. GESTIONAR COMPRAS (CAT, PROV, PROD, FAC, PAG)
   --------------------------------------------------------------------- */
CREATE TABLE dbo.Categoria (
    id_categoria INT IDENTITY(1,1) PRIMARY KEY,
    codigo AS ('CAT-' + RIGHT('000' + CAST(id_categoria AS VARCHAR(10)), 3)) PERSISTED,  -- generado (RF-CAT-01)
    nombre       VARCHAR(30) NOT NULL,
    activo       BIT         NOT NULL DEFAULT 1,
    CONSTRAINT UQ_Categoria_nombre UNIQUE (nombre),
    CONSTRAINT CK_Categoria_nombre CHECK (LEN(nombre) BETWEEN 3 AND 30)
);

CREATE TABLE dbo.Proveedor (
    id_proveedor INT IDENTITY(1,1) PRIMARY KEY,
    ruc          CHAR(13)     NOT NULL,
    razon_social VARCHAR(150) NOT NULL,
    direccion    VARCHAR(200) NOT NULL,
    ciudad       VARCHAR(60)  NOT NULL,
    telefono     CHAR(10)     NOT NULL,
    id_categoria INT          NOT NULL REFERENCES dbo.Categoria(id_categoria),
    activo       BIT          NOT NULL DEFAULT 1,
    CONSTRAINT UQ_Proveedor_ruc UNIQUE (ruc)
);

CREATE TABLE dbo.Producto (
    id_producto     INT IDENTITY(1,1) PRIMARY KEY,
    codigo          CHAR(9)       NOT NULL,             -- AAA-NNNNN
    nombre          VARCHAR(120)  NOT NULL,
    id_categoria    INT           NOT NULL REFERENCES dbo.Categoria(id_categoria),
    precio_unitario DECIMAL(10,2) NOT NULL,
    activo          BIT           NOT NULL DEFAULT 1,
    CONSTRAINT UQ_Producto_codigo UNIQUE (codigo),
    CONSTRAINT CK_Producto_precio CHECK (precio_unitario > 0)
);

CREATE TABLE dbo.Factura (
    id_factura        INT IDENTITY(1,1) PRIMARY KEY,
    numero            CHAR(17)      NOT NULL,           -- NNN-NNN-NNNNNNNNN
    fecha_emision     DATE          NOT NULL,
    fecha_vencimiento DATE          NULL,               -- usada por RF-PAG-04
    id_proveedor      INT           NOT NULL REFERENCES dbo.Proveedor(id_proveedor),
    total             DECIMAL(12,2) NOT NULL DEFAULT 0,
    pdf_ruta          VARCHAR(260)  NULL,               -- evidencia documental
    CONSTRAINT UQ_Factura_numero_proveedor UNIQUE (numero, id_proveedor)
);

CREATE TABLE dbo.DetalleFactura (
    id_detalle      INT IDENTITY(1,1) PRIMARY KEY,
    id_factura      INT           NOT NULL REFERENCES dbo.Factura(id_factura) ON DELETE CASCADE,
    id_producto     INT           NOT NULL REFERENCES dbo.Producto(id_producto),
    cantidad        INT           NOT NULL CHECK (cantidad > 0),
    precio_unitario DECIMAL(10,2) NOT NULL CHECK (precio_unitario > 0),
    subtotal AS (cantidad * precio_unitario) PERSISTED
);

CREATE TABLE dbo.Pago (
    id_pago           INT IDENTITY(1,1) PRIMARY KEY,
    id_factura        INT           NOT NULL REFERENCES dbo.Factura(id_factura),
    monto             DECIMAL(12,2) NOT NULL CHECK (monto > 0),
    fecha_pago        DATE          NOT NULL,
    forma_pago        VARCHAR(15)   NOT NULL CHECK (forma_pago IN ('Efectivo','Transferencia','Cheque')),
    num_transferencia VARCHAR(30)   NULL,
    num_documento     VARCHAR(30)   NULL,
    num_cheque        VARCHAR(30)   NULL,
    evidencia_ruta    VARCHAR(260)  NULL
);
GO

/* Vista de estado/saldo de cada factura (Pendiente / Parcial / Pagada) */
CREATE VIEW dbo.vw_FacturaResumen AS
SELECT f.id_factura, f.numero, f.fecha_emision, f.fecha_vencimiento,
       f.id_proveedor, pr.razon_social AS proveedor, f.total,
       ISNULL(p.pagado, 0)           AS pagado,
       f.total - ISNULL(p.pagado, 0) AS saldo,
       CASE WHEN ISNULL(p.pagado, 0) = 0      THEN 'Pendiente'
            WHEN ISNULL(p.pagado, 0) >= f.total THEN 'Pagada'
            ELSE 'Parcial' END        AS estado
FROM dbo.Factura f
JOIN dbo.Proveedor pr ON pr.id_proveedor = f.id_proveedor
LEFT JOIN (SELECT id_factura, SUM(monto) AS pagado FROM dbo.Pago GROUP BY id_factura) p
       ON p.id_factura = f.id_factura;
GO

/* ---------------------------------------------------------------------
   3. DATOS INICIALES (catálogos y datos de demostración)
   --------------------------------------------------------------------- */
INSERT INTO dbo.Rol (id_rol, codigo, nombre) VALUES
 (1, 'ADMINISTRADOR', 'Administrador'),
 (2, 'ANALISTA',      'Analista de Compras'),
 (3, 'GERENTE',       'Gerente General');

INSERT INTO dbo.Categoria (nombre, activo) VALUES
 ('Trofeos',1), ('Medallas',1), ('Placas',1), ('Grabado',1), ('Insumos',1), ('Cristalería',1), ('Empaques',0);

-- RUC de ejemplo válidos según el dígito verificador del SRI (RF-PROV-01)
INSERT INTO dbo.Proveedor (ruc, razon_social, direccion, ciudad, telefono, id_categoria, activo) VALUES
 ('1790012344001','Metales y Placas del Ecuador','Av. 10 de Agosto N24-15','Quito',  '0987654321',1,1),
 ('0992765437001','Cristalería Andina S.A.',     'Av. Cevallos y Lalama',  'Ambato', '0998877665',6,1),
 ('1791234561001','Grabados Láser Express',      'Av. América N35-20',     'Quito',  '0991122334',4,1),
 ('0190456781001','Insumos Deportivos del Sur',  'Av. Huayna Cápac 1-45',  'Cuenca', '0974455667',5,0);

INSERT INTO dbo.Producto (codigo, nombre, id_categoria, precio_unitario, activo) VALUES
 ('TRF-00125','Trofeo Copa Dorada 30cm',     1,45.00,1),
 ('MED-00380','Medalla Oro 50mm',            2, 8.50,1),
 ('PLA-00210','Placa Acrílico A4',           3,30.00,1),
 ('BAS-00090','Base Mármol Negra',           5,12.00,1),
 ('TRF-00131','Trofeo Estrella Cristal 25cm',1,52.00,1);

-- Fechas relativas a hoy para que el panel y las alertas siempre muestren datos
DECLARE @hoy DATE = CAST(GETDATE() AS DATE);

INSERT INTO dbo.Factura (numero, fecha_emision, fecha_vencimiento, id_proveedor) VALUES
 ('025-020-000388951', DATEADD(DAY,-5,@hoy),  DATEADD(DAY,25,@hoy), 1),
 ('001-010-000112233', DATEADD(DAY,-6,@hoy),  DATEADD(DAY, 1,@hoy), 2),
 ('003-002-000554120', DATEADD(DAY,-7,@hoy),  DATEADD(DAY, 3,@hoy), 3),
 ('025-020-000388744', DATEADD(DAY,-25,@hoy), DATEADD(DAY,-2,@hoy), 1),
 ('001-010-000112250', DATEADD(DAY,-15,@hoy), DATEADD(DAY,15,@hoy), 2);

INSERT INTO dbo.DetalleFactura (id_factura, id_producto, cantidad, precio_unitario) VALUES
 (1,1,10,45.00),(1,2,40,8.50),(1,3,15,30.00),
 (2,5,10,52.00),(2,3,10,30.00),(2,4,3,12.00),
 (3,3,10,30.00),(3,2,15,8.50),
 (4,1,30,45.00),(4,4,55,12.00),
 (5,5,6,52.00);

UPDATE f SET total = d.suma
FROM dbo.Factura f
JOIN (SELECT id_factura, SUM(subtotal) AS suma FROM dbo.DetalleFactura GROUP BY id_factura) d
  ON d.id_factura = f.id_factura;

INSERT INTO dbo.Pago (id_factura, monto, fecha_pago, forma_pago, num_transferencia, num_documento, num_cheque) VALUES
 (1, 1240.00, DATEADD(DAY,-1,@hoy), 'Transferencia', '000123456', NULL, NULL),
 (2,  400.00, DATEADD(DAY,-2,@hoy), 'Efectivo',      NULL, NULL, NULL),
 (5,  312.00, DATEADD(DAY,-10,@hoy),'Cheque',        NULL, '001-001', '0004521');
GO

/* Usuario de la aplicación: si existe el login 'sgc_app', se le da acceso
   de lectura/escritura (solo a esta base). Crear el login con:
   CREATE LOGIN sgc_app WITH PASSWORD = N'<clave>', DEFAULT_DATABASE = SGC_TrofeosSanchez; */
IF SUSER_ID('sgc_app') IS NOT NULL
BEGIN
    CREATE USER sgc_app FOR LOGIN sgc_app;
    ALTER ROLE db_datareader ADD MEMBER sgc_app;
    ALTER ROLE db_datawriter ADD MEMBER sgc_app;
END
GO

SELECT 'Base SGC_TrofeosSanchez creada correctamente' AS resultado;
GO
