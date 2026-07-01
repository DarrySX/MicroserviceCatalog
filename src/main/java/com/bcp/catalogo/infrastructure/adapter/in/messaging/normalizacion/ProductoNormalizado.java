package com.bcp.catalogo.infrastructure.adapter.in.messaging.normalizacion;

import com.bcp.catalogo.domain.model.TipoProducto;
import java.math.BigDecimal;

/**
 * Resultado de normalizar un mensaje externo: valores ya canónicos (tipo del
 * dominio, tasa como fracción) listos para construir el comando de ingesta.
 */
public record ProductoNormalizado(String nombre, TipoProducto tipo, BigDecimal tasaInteres) {
}
