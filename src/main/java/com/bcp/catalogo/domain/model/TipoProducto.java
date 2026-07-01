package com.bcp.catalogo.domain.model;

/**
 * Tipos de producto financiero que administra el catálogo.
 * El dominio conoce sus valores válidos; ninguna capa externa puede inventar otro.
 */
public enum TipoProducto {
    CUENTA,
    TARJETA,
    PRESTAMO,
    SEGURO
}
