package com.bcp.catalogo.domain.exception;

/**
 * Se lanza cuando se intenta crear o mutar un producto violando una regla de
 * negocio del dominio (nombre vacío, tasa fuera de rango, transición de estado
 * inválida, etc.). Es una excepción de negocio, no técnica.
 */
public class ProductoInvalidoException extends RuntimeException {

    public ProductoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
