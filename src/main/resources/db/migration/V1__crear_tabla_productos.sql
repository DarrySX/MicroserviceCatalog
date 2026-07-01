-- Esquema inicial del catálogo de productos financieros.
-- El id lo genera el dominio (UUID), no la base de datos.
CREATE TABLE productos (
    id            UUID          NOT NULL,
    nombre        VARCHAR(100)  NOT NULL,
    tipo          VARCHAR(20)   NOT NULL,
    tasa_interes  NUMERIC(5, 4) NOT NULL,
    estado        VARCHAR(20)   NOT NULL,
    CONSTRAINT pk_productos PRIMARY KEY (id),
    CONSTRAINT chk_productos_tipo   CHECK (tipo IN ('CUENTA', 'TARJETA', 'PRESTAMO', 'SEGURO')),
    CONSTRAINT chk_productos_estado CHECK (estado IN ('ACTIVO', 'INACTIVO')),
    CONSTRAINT chk_productos_tasa   CHECK (tasa_interes >= 0 AND tasa_interes <= 1)
);

-- Las consultas de catálogo son intensivas en lectura; indexamos los filtros habituales.
CREATE INDEX idx_productos_tipo   ON productos (tipo);
CREATE INDEX idx_productos_estado ON productos (estado);
