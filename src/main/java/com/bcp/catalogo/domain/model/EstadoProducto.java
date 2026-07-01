package com.bcp.catalogo.domain.model;

/**
 * Estado del ciclo de vida de un producto en el catálogo.
 * Un producto ACTIVO puede ofrecerse; uno INACTIVO queda fuera de oferta.
 */
public enum EstadoProducto {
    ACTIVO,
    INACTIVO
}
