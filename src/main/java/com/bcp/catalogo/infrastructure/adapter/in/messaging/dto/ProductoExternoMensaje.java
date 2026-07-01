package com.bcp.catalogo.infrastructure.adapter.in.messaging.dto;

import java.math.BigDecimal;

/**
 * Mensaje crudo de un producto tal como lo publica una fuente externa en Kafka.
 * Sus valores NO son canónicos: el {@code tipo} y la escala de la {@code tasa}
 * varían según la {@code fuente}; por eso cada fuente tiene su normalizador.
 *
 * @param idExterno identificador del producto en la fuente de origen (idempotencia)
 * @param fuente    discriminador que selecciona la estrategia de normalización
 * @param nombre    nombre del producto
 * @param tipo      código de tipo en el formato propio de la fuente
 * @param tasa      tasa en la escala propia de la fuente (fracción o porcentaje)
 */
public record ProductoExternoMensaje(
        String idExterno,
        String fuente,
        String nombre,
        String tipo,
        BigDecimal tasa) {
}
