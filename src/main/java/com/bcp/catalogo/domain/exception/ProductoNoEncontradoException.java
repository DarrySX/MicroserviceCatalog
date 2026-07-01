package com.bcp.catalogo.domain.exception;

import java.util.UUID;

/**
 * Se lanza cuando se solicita un producto que no existe en el catálogo.
 * La capa web la traducirá a un 404.
 */
public class ProductoNoEncontradoException extends RuntimeException {

    public ProductoNoEncontradoException(UUID id) {
        super("No se encontró el producto con id: " + id);
    }

    public ProductoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
