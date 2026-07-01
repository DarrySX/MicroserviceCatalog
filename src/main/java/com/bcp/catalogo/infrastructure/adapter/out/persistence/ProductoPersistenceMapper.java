package com.bcp.catalogo.infrastructure.adapter.out.persistence;

import com.bcp.catalogo.domain.model.Producto;
import com.bcp.catalogo.domain.model.TasaInteres;

/**
 * Traduce entre la entidad JPA y el modelo de dominio, manteniéndolos desacoplados:
 * el dominio no sabe de JPA y la entidad no arrastra lógica de negocio.
 */
final class ProductoPersistenceMapper {

    private ProductoPersistenceMapper() {
    }

    static ProductoEntity aEntidad(Producto producto) {
        return new ProductoEntity(
                producto.getId(),
                producto.getNombre(),
                producto.getTipo(),
                producto.getTasa().valor(),
                producto.getEstado());
    }

    static Producto aDominio(ProductoEntity entidad) {
        return Producto.reconstituir(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getTipo(),
                TasaInteres.de(entidad.getTasaInteres()),
                entidad.getEstado());
    }
}
