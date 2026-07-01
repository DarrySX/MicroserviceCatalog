package com.bcp.catalogo.infrastructure.adapter.in.web.dto;

import com.bcp.catalogo.domain.model.TipoProducto;
import java.math.BigDecimal;

/**
 * DTO de salida con la tasa de referencia de un tipo de producto.
 */
public record TasaReferenciaResponse(TipoProducto tipo, BigDecimal tasaReferencia) {
}
