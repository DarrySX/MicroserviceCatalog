package com.bcp.catalogo.application.port.out;

import com.bcp.catalogo.domain.model.Producto;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida: lo que la aplicación necesita para persistir y recuperar
 * productos, expresado en términos del dominio (nunca de JPA).
 *
 * <p>La capa de aplicación depende de esta abstracción (DIP); un adaptador de
 * infraestructura la implementará (PostgreSQL, en memoria para tests, etc.).</p>
 */
public interface ProductoRepositoryPort {

    Producto guardar(Producto producto);

    Optional<Producto> buscarPorId(UUID id);

    List<Producto> listarTodos();
}
