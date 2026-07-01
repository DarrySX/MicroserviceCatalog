package com.bcp.catalogo.application.port.out;

/**
 * Puerto de salida para la idempotencia de la ingesta: recuerda qué eventos ya
 * fueron procesados, de forma que un mismo evento (misma clave) no genere un
 * producto duplicado si llega más de una vez.
 */
public interface RegistroEventosPort {

    boolean yaProcesado(String claveEvento);

    void registrar(String claveEvento);
}
