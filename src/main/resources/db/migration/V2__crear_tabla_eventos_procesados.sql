-- Registro de idempotencia de la ingesta: cada evento externo procesado deja su
-- clave única. Un mismo evento (misma clave) no vuelve a crear un producto.
CREATE TABLE eventos_procesados (
    clave         VARCHAR(255) NOT NULL,
    procesado_en  TIMESTAMP    NOT NULL,
    CONSTRAINT pk_eventos_procesados PRIMARY KEY (clave)
);
