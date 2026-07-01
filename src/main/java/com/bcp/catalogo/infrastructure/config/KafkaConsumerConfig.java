package com.bcp.catalogo.infrastructure.config;

import com.bcp.catalogo.infrastructure.adapter.in.messaging.KafkaTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Configuración del consumo resiliente de Kafka:
 * <ul>
 *   <li>reintentos acotados ante fallos transitorios;</li>
 *   <li>derivación a una Dead Letter Queue cuando se agotan los reintentos, para
 *       no bloquear el topic ni perder el mensaje (se puede reprocesar).</li>
 * </ul>
 * Spring Boot aplica automáticamente el {@link DefaultErrorHandler} declarado como
 * bean al contenedor de listeners autoconfigurado.
 */
@Configuration
public class KafkaConsumerConfig {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumerConfig.class);

    private static final long INTERVALO_REINTENTO_MS = 1_000L;
    private static final long MAX_REINTENTOS = 2L;

    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (registro, excepcion) -> {
                    log.error("Enviando a la DLQ '{}' el mensaje del topic '{}': {}",
                            KafkaTopics.PRODUCTOS_DLQ, registro.topic(), excepcion.getMessage());
                    return new TopicPartition(KafkaTopics.PRODUCTOS_DLQ, registro.partition());
                });
        return new DefaultErrorHandler(recoverer, new FixedBackOff(INTERVALO_REINTENTO_MS, MAX_REINTENTOS));
    }

    @Bean
    public NewTopic productosEntradaTopic() {
        return TopicBuilder.name(KafkaTopics.PRODUCTOS_ENTRADA).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic productosDlqTopic() {
        return TopicBuilder.name(KafkaTopics.PRODUCTOS_DLQ).partitions(1).replicas(1).build();
    }
}
