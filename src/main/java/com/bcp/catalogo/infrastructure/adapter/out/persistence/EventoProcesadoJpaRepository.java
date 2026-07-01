package com.bcp.catalogo.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data para las marcas de idempotencia de la ingesta.
 */
public interface EventoProcesadoJpaRepository extends JpaRepository<EventoProcesadoEntity, String> {
}
