package com.bcp.catalogo.application.port.in;

import com.bcp.catalogo.domain.model.TipoProducto;
import java.math.BigDecimal;

/**
 * Puerto de entrada: consultar la tasa de interés de referencia para un tipo de
 * producto (proveniente de un servicio externo, protegido con Circuit Breaker).
 */
public interface ConsultarTasaReferenciaUseCase {

    BigDecimal consultarPorTipo(TipoProducto tipo);
}
