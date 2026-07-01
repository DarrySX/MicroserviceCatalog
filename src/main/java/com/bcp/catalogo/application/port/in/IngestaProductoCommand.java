package com.bcp.catalogo.application.port.in;

import com.bcp.catalogo.domain.model.TipoProducto;
import java.math.BigDecimal;

/**
 * Comando de ingesta de un producto proveniente de una fuente externa. Sus valores
 * ya vienen normalizados (canónicos): el tipo es del dominio y la tasa es una
 * fracción. La {@code claveIdempotencia} identifica de forma única el evento de
 * origen (p. ej. {@code "CORE_BANCARIO:EXT-123"}) para no procesarlo dos veces.
 */
public record IngestaProductoCommand(
        String claveIdempotencia,
        String nombre,
        TipoProducto tipo,
        BigDecimal tasaInteres) {
}
