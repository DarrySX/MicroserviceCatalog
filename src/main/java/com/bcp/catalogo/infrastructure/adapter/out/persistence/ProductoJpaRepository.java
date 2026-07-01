package com.bcp.catalogo.infrastructure.adapter.out.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA sobre {@link ProductoEntity}. Es un detalle de
 * infraestructura; la aplicación nunca lo ve (depende del puerto de salida).
 */
public interface ProductoJpaRepository extends JpaRepository<ProductoEntity, UUID> {
}
