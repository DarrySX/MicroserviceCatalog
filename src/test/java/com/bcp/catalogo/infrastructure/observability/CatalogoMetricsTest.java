package com.bcp.catalogo.infrastructure.observability;

import static org.assertj.core.api.Assertions.assertThat;

import com.bcp.catalogo.domain.model.TipoProducto;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("CatalogoMetrics")
class CatalogoMetricsTest {

    @Test
    @DisplayName("cuenta los productos creados segmentados por origen y tipo")
    void cuentaProductosCreados() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        CatalogoMetrics metrics = new CatalogoMetrics(registry);

        metrics.productoCreado("rest", TipoProducto.CUENTA);
        metrics.productoCreado("rest", TipoProducto.CUENTA);
        metrics.productoCreado("kafka", TipoProducto.TARJETA);

        assertThat(registry.get("catalogo.productos.creados")
                .tags("origen", "rest", "tipo", "CUENTA").counter().count()).isEqualTo(2.0);
        assertThat(registry.get("catalogo.productos.creados")
                .tags("origen", "kafka", "tipo", "TARJETA").counter().count()).isEqualTo(1.0);
    }
}
