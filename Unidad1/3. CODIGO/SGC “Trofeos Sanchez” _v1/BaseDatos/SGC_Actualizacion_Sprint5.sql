/* =====================================================================
   SGC - Trofeos Sánchez  |  Actualización de una base YA creada
   Agrega lo que necesitan los Sprints 1 a 5 (RF-SIS-03) sin borrar datos.
   Se puede ejecutar varias veces. Si la base se crea de cero con
   SGC_Nivel0.sql, este script no hace falta.
   ===================================================================== */
USE SGC_TrofeosSanchez;
GO
IF OBJECT_ID('dbo.TokenRestablecimiento') IS NULL
CREATE TABLE dbo.TokenRestablecimiento (
    id_token         INT IDENTITY(1,1) PRIMARY KEY,
    id_usuario       INT          NOT NULL REFERENCES dbo.Usuario(id_usuario),
    token            CHAR(64)     NOT NULL,              -- SHA-256 del token enviado por correo
    fecha_creacion   DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    fecha_expiracion DATETIME2(0) NOT NULL,              -- creación + 30 minutos
    usado            BIT          NOT NULL DEFAULT 0,    -- un solo uso
    CONSTRAINT UQ_TokenRestablecimiento_token UNIQUE (token)
);
GO
SELECT 'Base actualizada: tabla TokenRestablecimiento disponible' AS resultado;
GO
