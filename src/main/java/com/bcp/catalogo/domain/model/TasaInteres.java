package com.bcp.catalogo.domain.model;

import com.bcp.catalogo.domain.exception.ProductoInvalidoException;
import java.math.BigDecimal;

/**
 * Value Object que representa la tasa de interés de un producto, expresada como
 * fracción anual (ej. 0.03 = 3%). Es inmutable y valida sus propias invariantes:
 * no puede ser negativa ni superar el 100%.
 *
 * <p>Se usa {@link BigDecimal} (no double) por exactitud: en banca los errores de
 * redondeo de punto flotante son inaceptables.</p>
 */
public record TasaInteres(BigDecimal valor) {

    private static final BigDecimal MINIMA = BigDecimal.ZERO;
    private static final BigDecimal MAXIMA = BigDecimal.ONE; // 1.0 = 100%

    public TasaInteres {
        if (valor == null) {
            throw new ProductoInvalidoException("La tasa de interés es obligatoria");
        }
        if (valor.compareTo(MINIMA) < 0) {
            throw new ProductoInvalidoException("La tasa de interés no puede ser negativa");
        }
        if (valor.compareTo(MAXIMA) > 0) {
            throw new ProductoInvalidoException("La tasa de interés no puede superar el 100% (1.0)");
        }
    }

    /** Fábrica expresiva para construir la tasa desde un valor decimal. */
    public static TasaInteres de(BigDecimal valor) {
        return new TasaInteres(valor);
    }
}
