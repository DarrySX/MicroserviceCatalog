package com.bcp.catalogo.application.port.in;

import com.bcp.catalogo.domain.model.Producto;
import java.util.Optional;

/**
 * Puerto de entrada: ingestar un producto recibido de una fuente externa (Kafka).
 * Es idempotente: si el evento ya fue procesado, no vuelve a crear el producto.
 */
public interface IngestarProductoUseCase {

    /**
     * @return el producto creado, o {@code Optional.empty()} si el evento ya se
     *         había procesado (duplicado) y se ignoró.
     */
    Optional<Producto> ingestar(IngestaProductoCommand comando);
}
