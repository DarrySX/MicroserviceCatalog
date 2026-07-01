package com.bcp.catalogo.infrastructure.adapter.in.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.bcp.catalogo.TestcontainersConfiguration;
import com.bcp.catalogo.application.port.out.ProductoRepositoryPort;
import com.bcp.catalogo.domain.model.Producto;
import com.bcp.catalogo.domain.model.TipoProducto;
import com.bcp.catalogo.infrastructure.adapter.in.messaging.dto.ProductoExternoMensaje;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;

/**
 * Prueba de integración de la ingesta asíncrona: publica eventos en el topic de
 * entrada y verifica que el producto normalizado aparece en la base de datos,
 * cubriendo normalización por fuente e idempotencia. Usa Kafka y PostgreSQL reales
 * (Testcontainers).
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@DisplayName("Ingesta Kafka (integración)")
class ProductoIngestaKafkaIT {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private ProductoRepositoryPort productoRepository;

    private Optional<Producto> buscarPorNombre(String nombre) {
        return productoRepository.listarTodos().stream()
                .filter(p -> p.getNombre().equals(nombre))
                .findFirst();
    }

    private long contarPorNombre(String nombre) {
        return productoRepository.listarTodos().stream()
                .filter(p -> p.getNombre().equals(nombre))
                .count();
    }

    @Test
    @DisplayName("un evento del core bancario se normaliza y persiste")
    void ingestaDesdeCoreBancario() {
        ProductoExternoMensaje mensaje = new ProductoExternoMensaje(
                "CORE-1", "CORE_BANCARIO", "Cuenta Sueldo Core", "01", new BigDecimal("0.0350"));

        kafkaTemplate.send(KafkaTopics.PRODUCTOS_ENTRADA, mensaje.idExterno(), mensaje);

        await().atMost(Duration.ofSeconds(30)).untilAsserted(() -> {
            Optional<Producto> producto = buscarPorNombre("Cuenta Sueldo Core");
            assertThat(producto).isPresent();
            assertThat(producto.get().getTipo()).isEqualTo(TipoProducto.CUENTA);
            assertThat(producto.get().getTasa().valor()).isEqualByComparingTo("0.0350");
        });
    }

    @Test
    @DisplayName("un evento del partner fintech convierte el porcentaje a fracción")
    void ingestaDesdePartnerFintech() {
        ProductoExternoMensaje mensaje = new ProductoExternoMensaje(
                "PART-1", "PARTNER_FINTECH", "Tarjeta Partner", "TARJETA", new BigDecimal("12.0"));

        kafkaTemplate.send(KafkaTopics.PRODUCTOS_ENTRADA, mensaje.idExterno(), mensaje);

        await().atMost(Duration.ofSeconds(30)).untilAsserted(() -> {
            Optional<Producto> producto = buscarPorNombre("Tarjeta Partner");
            assertThat(producto).isPresent();
            assertThat(producto.get().getTipo()).isEqualTo(TipoProducto.TARJETA);
            assertThat(producto.get().getTasa().valor()).isEqualByComparingTo("0.1200");
        });
    }

    @Test
    @DisplayName("un evento duplicado (misma clave) no crea un segundo producto")
    void ingestaIdempotente() {
        ProductoExternoMensaje mensaje = new ProductoExternoMensaje(
                "DUP-1", "CORE_BANCARIO", "Prestamo Idempotente", "03", new BigDecimal("0.4500"));

        kafkaTemplate.send(KafkaTopics.PRODUCTOS_ENTRADA, mensaje.idExterno(), mensaje);
        kafkaTemplate.send(KafkaTopics.PRODUCTOS_ENTRADA, mensaje.idExterno(), mensaje);

        // Aparece exactamente uno y se mantiene en uno pese al duplicado.
        await().atMost(Duration.ofSeconds(30))
                .until(() -> contarPorNombre("Prestamo Idempotente") == 1);
        await().during(Duration.ofSeconds(3)).atMost(Duration.ofSeconds(10))
                .until(() -> contarPorNombre("Prestamo Idempotente") == 1);
    }
}
