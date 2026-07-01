package com.bcp.catalogo.infrastructure.adapter.in.messaging.normalizacion;

import com.bcp.catalogo.infrastructure.adapter.in.messaging.dto.ProductoExternoMensaje;

/**
 * Estrategia de normalización por fuente (patrón Strategy). Cada fuente externa
 * expresa los productos a su manera; una implementación traduce ese formato al
 * modelo canónico.
 *
 * <p>Principio Abierto/Cerrado: agregar una fuente nueva = crear una nueva
 * implementación {@code @Component}, sin tocar el código existente. El
 * {@link NormalizadorProductoResolver} la descubre y registra automáticamente.</p>
 */
public interface NormalizadorProductoStrategy {

    /** Código de la fuente que esta estrategia sabe normalizar (ej. "CORE_BANCARIO"). */
    String fuenteSoportada();

    ProductoNormalizado normalizar(ProductoExternoMensaje mensaje);
}
