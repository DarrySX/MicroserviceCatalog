package com.bcp.catalogo.application.port.in;

import com.bcp.catalogo.domain.model.Producto;

/**
 * Puerto de entrada: dar de alta un producto en el catálogo.
 * Interfaz pequeña y de una sola intención (ISP + SRP).
 */
public interface CrearProductoUseCase {

    Producto crear(CrearProductoCommand comando);
}
