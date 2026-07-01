package com.bcp.catalogo.infrastructure.adapter.out.persistence;

import com.bcp.catalogo.application.port.out.RegistroEventosPort;
import java.time.Instant;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Adaptador de salida que implementa la idempotencia de la ingesta sobre PostgreSQL.
 * Se apoya en la clave primaria de {@code eventos_procesados} para la unicidad.
 */
@Component
public class RegistroEventosAdapter implements RegistroEventosPort {

    private final EventoProcesadoJpaRepository repository;

    public RegistroEventosAdapter(EventoProcesadoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean yaProcesado(String claveEvento) {
        return repository.existsById(claveEvento);
    }

    @Override
    @Transactional
    public void registrar(String claveEvento) {
        repository.save(new EventoProcesadoEntity(claveEvento, Instant.now()));
    }
}
