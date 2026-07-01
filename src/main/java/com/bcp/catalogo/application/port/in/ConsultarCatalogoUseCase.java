package com.bcp.catalogo.application.port.in;

import com.bcp.catalogo.domain.model.Producto;
import java.util.List;
import java.util.UUID;

/**
 * Puerto de entrada: consultar el catálogo de productos.
 */
public interface ConsultarCatalogoUseCase {

    List<Producto> listar();

    /**
     * Recupera un producto por su id.
     *
     * @throws com.bcp.catalogo.domain.exception.ProductoNoEncontradoException si no existe
     */
    Producto buscarPorId(UUID id);
}
