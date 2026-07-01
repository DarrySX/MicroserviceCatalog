package com.bcp.catalogo.application.port.out;

import com.bcp.catalogo.domain.model.TipoProducto;
import java.math.BigDecimal;

/**
 * Puerto de salida hacia un servicio externo que provee la tasa de interés de
 * referencia por tipo de producto. La aplicación depende de esta abstracción; el
 * adaptador que la implemente decide la tecnología (REST) y la resiliencia.
 */
public interface TasaReferenciaPort {

    BigDecimal obtenerTasaDeReferencia(TipoProducto tipo);
}
