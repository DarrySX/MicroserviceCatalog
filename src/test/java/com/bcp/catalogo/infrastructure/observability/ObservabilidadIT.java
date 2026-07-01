package com.bcp.catalogo.infrastructure.observability;

import static org.assertj.core.api.Assertions.assertThat;

import com.bcp.catalogo.TestcontainersConfiguration;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Prueba de integración de observabilidad: el endpoint de salud responde UP (lo
 * consume Kubernetes) y el tracer genera un traceId (con el que se correlacionan
 * los logs y las trazas distribuidas en Dynatrace/Kibana).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@DisplayName("Observabilidad (integración)")
class ObservabilidadIT {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private Tracer tracer;

    @Test
    @DisplayName("/actuator/health responde UP (público, sin token)")
    void healthResponderUp() {
        ResponseEntity<String> respuesta = restTemplate.getForEntity("/actuator/health", String.class);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getBody()).contains("\"status\":\"UP\"");
    }

    @Test
    @DisplayName("la documentación OpenAPI es accesible sin token")
    void openApiAccesible() {
        ResponseEntity<String> respuesta = restTemplate.getForEntity("/v3/api-docs", String.class);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getBody()).contains("Catálogo de Productos Financieros");
    }

    @Test
    @DisplayName("el tracer genera un traceId para correlacionar la petición")
    void tracerGeneraTraceId() {
        Span span = tracer.nextSpan().start();
        try (Tracer.SpanInScope ignored = tracer.withSpan(span)) {
            assertThat(span.context().traceId()).isNotBlank();
        } finally {
            span.end();
        }
    }
}
