package com.bcp.catalogo.infrastructure.adapter.out.tasas;

import static org.assertj.core.api.Assertions.assertThat;

import com.bcp.catalogo.application.port.out.TasaReferenciaPort;
import com.bcp.catalogo.domain.model.TipoProducto;
import com.bcp.catalogo.infrastructure.config.RestClientConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Prueba de integración de la resiliencia del adaptador de tasas. Apunta el cliente
 * a un puerto cerrado (servicio caído) y verifica que, tras suficientes fallos, el
 * Circuit Breaker se ABRE y las llamadas responden con la tasa por defecto (fallback),
 * sin propagar el error.
 *
 * <p>Usa un contexto mínimo (solo Resilience4j + el adaptador), sin BD ni Kafka.</p>
 */
@SpringBootTest(
        classes = ServicioTasasResilienciaIT.ConfiguracionMinima.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "servicio.tasas.base-url=http://localhost:59999",
                "resilience4j.retry.instances.servicioTasas.max-attempts=1",
                "resilience4j.circuitbreaker.instances.servicioTasas.sliding-window-size=5",
                "resilience4j.circuitbreaker.instances.servicioTasas.minimum-number-of-calls=5",
                "resilience4j.circuitbreaker.instances.servicioTasas.failure-rate-threshold=50",
                "resilience4j.circuitbreaker.instances.servicioTasas.wait-duration-in-open-state=30s",
                "resilience4j.circuitbreaker.instances.servicioTasas.automatic-transition-from-open-to-half-open-enabled=false"
        })
@DisplayName("Resiliencia del servicio de tasas (integración)")
class ServicioTasasResilienciaIT {

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(exclude = {
            DataSourceAutoConfiguration.class,
            DataSourceTransactionManagerAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class,
            FlywayAutoConfiguration.class,
            KafkaAutoConfiguration.class,
            SecurityAutoConfiguration.class})
    @Import({RestClientConfig.class, ServicioTasasAdapter.class})
    static class ConfiguracionMinima {
    }

    @Autowired
    private TasaReferenciaPort tasaReferencia;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @Test
    @DisplayName("con el servicio caído, el circuito abre y responde el fallback")
    void abreElCircuitoYDegrada() {
        CircuitBreaker circuito = circuitBreakerRegistry.circuitBreaker(ServicioTasasAdapter.INSTANCIA);
        assertThat(circuito.getState()).isEqualTo(CircuitBreaker.State.CLOSED);

        // Cada llamada falla (puerto cerrado) y devuelve la tasa por defecto de CUENTA.
        for (int i = 0; i < 5; i++) {
            BigDecimal tasa = tasaReferencia.obtenerTasaDeReferencia(TipoProducto.CUENTA);
            assertThat(tasa).isEqualByComparingTo("0.0200");
        }

        // Tras superar el umbral de fallos, el circuito queda ABIERTO.
        assertThat(circuito.getState()).isEqualTo(CircuitBreaker.State.OPEN);

        // Con el circuito abierto, la llamada se cortocircuita pero sigue devolviendo el fallback.
        BigDecimal tasaTarjeta = tasaReferencia.obtenerTasaDeReferencia(TipoProducto.TARJETA);
        assertThat(tasaTarjeta).isEqualByComparingTo("0.4000");
    }
}
