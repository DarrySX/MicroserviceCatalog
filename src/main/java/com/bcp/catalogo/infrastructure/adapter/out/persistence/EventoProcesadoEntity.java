package com.bcp.catalogo.infrastructure.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Marca de idempotencia: la clave de un evento externo ya procesado. Su clave
 * primaria natural garantiza que no se registre dos veces el mismo evento.
 */
@Entity
@Table(name = "eventos_procesados")
public class EventoProcesadoEntity {

    @Id
    @Column(name = "clave", nullable = false, updatable = false, length = 255)
    private String clave;

    @Column(name = "procesado_en", nullable = false)
    private Instant procesadoEn;

    protected EventoProcesadoEntity() {
    }

    public EventoProcesadoEntity(String clave, Instant procesadoEn) {
        this.clave = clave;
        this.procesadoEn = procesadoEn;
    }

    public String getClave() {
        return clave;
    }

    public Instant getProcesadoEn() {
        return procesadoEn;
    }
}
