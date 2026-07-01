package com.bcp.catalogo.infrastructure.observability;

import com.bcp.catalogo.domain.model.TipoProducto;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

/**
 * Métricas de negocio del catálogo (además de las técnicas de la JVM/HTTP). Expone
 * cuántos productos se dan de alta, segmentados por origen (REST o Kafka) y tipo,
 * de forma que el negocio pueda observarse en Prometheus/Grafana o Dynatrace.
 *
 * <p>Vive en infraestructura para no acoplar la capa de aplicación a Micrometer.</p>
 */
@Component
public class CatalogoMetrics {

    private static final String CONTADOR_PRODUCTOS_CREADOS = "catalogo.productos.creados";

    private final MeterRegistry meterRegistry;

    public CatalogoMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public void productoCreado(String origen, TipoProducto tipo) {
        meterRegistry.counter(CONTADOR_PRODUCTOS_CREADOS, "origen", origen, "tipo", tipo.name())
                .increment();
    }
}
