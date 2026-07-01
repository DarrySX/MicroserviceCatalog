package com.bcp.catalogo.application.service;

import com.bcp.catalogo.application.port.in.ConsultarTasaReferenciaUseCase;
import com.bcp.catalogo.application.port.out.TasaReferenciaPort;
import com.bcp.catalogo.domain.model.TipoProducto;
import java.math.BigDecimal;

/**
 * Caso de uso de consulta de tasa de referencia. Delega en el puerto de salida; la
 * resiliencia (Circuit Breaker, reintentos, fallback) es responsabilidad del
 * adaptador, no de este servicio.
 */
public class ConsultarTasaReferenciaService implements ConsultarTasaReferenciaUseCase {

    private final TasaReferenciaPort tasaReferencia;

    public ConsultarTasaReferenciaService(TasaReferenciaPort tasaReferencia) {
        this.tasaReferencia = tasaReferencia;
    }

    @Override
    public BigDecimal consultarPorTipo(TipoProducto tipo) {
        return tasaReferencia.obtenerTasaDeReferencia(tipo);
    }
}
