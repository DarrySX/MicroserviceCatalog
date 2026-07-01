package com.bcp.catalogo.infrastructure.adapter.in.messaging.normalizacion;

/**
 * Se lanza cuando llega un mensaje de una fuente para la que no existe estrategia
 * de normalización. El error handler de Kafka enviará el mensaje a la DLQ.
 */
public class FuenteNoSoportadaException extends RuntimeException {

    public FuenteNoSoportadaException(String fuente) {
        super("No existe un normalizador para la fuente: " + fuente);
    }
}
