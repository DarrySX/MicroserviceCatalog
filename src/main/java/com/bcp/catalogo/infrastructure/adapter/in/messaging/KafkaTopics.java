package com.bcp.catalogo.infrastructure.adapter.in.messaging;

/**
 * Nombres de los topics de Kafka del catálogo, en un único lugar.
 */
public final class KafkaTopics {

    /** Topic de entrada de productos desde fuentes externas. */
    public static final String PRODUCTOS_ENTRADA = "catalogo.productos.entrada";

    /** Dead Letter Queue: mensajes que fallaron tras agotar los reintentos. */
    public static final String PRODUCTOS_DLQ = "catalogo.productos.dlq";

    private KafkaTopics() {
    }
}
