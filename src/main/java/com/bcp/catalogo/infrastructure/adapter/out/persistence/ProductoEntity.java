package com.bcp.catalogo.infrastructure.adapter.out.persistence;

import com.bcp.catalogo.domain.model.EstadoProducto;
import com.bcp.catalogo.domain.model.TipoProducto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Representación de un producto en la base de datos (JPA). Es un detalle de
 * infraestructura: existe SOLO en esta capa y nunca se expone al dominio ni al API.
 * El mapeo entidad↔dominio lo hace {@link ProductoPersistenceMapper}.
 */
@Entity
@Table(name = "productos")
public class ProductoEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private TipoProducto tipo;

    @Column(name = "tasa_interes", nullable = false, precision = 5, scale = 4)
    private BigDecimal tasaInteres;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoProducto estado;

    /** Requerido por JPA; no usar en código de aplicación. */
    protected ProductoEntity() {
    }

    public ProductoEntity(UUID id, String nombre, TipoProducto tipo, BigDecimal tasaInteres, EstadoProducto estado) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.tasaInteres = tasaInteres;
        this.estado = estado;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoProducto getTipo() {
        return tipo;
    }

    public BigDecimal getTasaInteres() {
        return tasaInteres;
    }

    public EstadoProducto getEstado() {
        return estado;
    }
}
