package com.bcp.catalogo.infrastructure.adapter.out.tasas;

import java.math.BigDecimal;

/**
 * Respuesta del servicio externo de tasas. DTO propio del adaptador: aísla el
 * contrato del proveedor externo del resto del sistema.
 */
public record TasaExternaResponse(BigDecimal tasaReferencia) {
}
