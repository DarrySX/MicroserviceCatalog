package com.bcp.catalogo.infrastructure.adapter.in.web.dto;

import com.bcp.catalogo.domain.model.EstadoProducto;
import com.bcp.catalogo.domain.model.Producto;
import com.bcp.catalogo.domain.model.TipoProducto;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO de salida que representa un producto en el API. Nunca se expone la entidad
 * JPA ni el objeto de dominio directamente: se mapea aquí.
 */
public record ProductoResponse(
        UUID id,
        String nombre,
        TipoProducto tipo,
        BigDecimal tasaInteres,
        EstadoProducto estado) {

    public static ProductoResponse desde(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getTipo(),
                producto.getTasa().valor(),
                producto.getEstado());
    }
}
