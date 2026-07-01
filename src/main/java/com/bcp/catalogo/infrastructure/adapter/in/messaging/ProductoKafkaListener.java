package com.bcp.catalogo.infrastructure.adapter.in.messaging;

import com.bcp.catalogo.application.port.in.IngestaProductoCommand;
import com.bcp.catalogo.application.port.in.IngestarProductoUseCase;
import com.bcp.catalogo.infrastructure.adapter.in.messaging.dto.ProductoExternoMensaje;
import com.bcp.catalogo.infrastructure.adapter.in.messaging.normalizacion.NormalizadorProductoResolver;
import com.bcp.catalogo.infrastructure.adapter.in.messaging.normalizacion.ProductoNormalizado;
import com.bcp.catalogo.infrastructure.observability.CatalogoMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Adaptador de entrada asíncrono: consume productos de fuentes externas desde Kafka.
 * Normaliza el mensaje según su fuente (Strategy) y delega la ingesta idempotente
 * al caso de uso. Cualquier excepción propaga al error handler, que reintenta y,
 * si persiste, deriva el mensaje a la DLQ.
 *
 * <p>El método es transaccional para que "comprobar idempotencia → guardar producto
 * → registrar evento" sea atómico.</p>
 */
@Component
public class ProductoKafkaListener {

    private static final Logger log = LoggerFactory.getLogger(ProductoKafkaListener.class);

    private final NormalizadorProductoResolver resolver;
    private final IngestarProductoUseCase ingestarProducto;
    private final CatalogoMetrics metrics;

    public ProductoKafkaListener(NormalizadorProductoResolver resolver,
                                 IngestarProductoUseCase ingestarProducto,
                                 CatalogoMetrics metrics) {
        this.resolver = resolver;
        this.ingestarProducto = ingestarProducto;
        this.metrics = metrics;
    }

    @KafkaListener(topics = KafkaTopics.PRODUCTOS_ENTRADA, groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void escuchar(ProductoExternoMensaje mensaje) {
        ProductoNormalizado normalizado = resolver.resolver(mensaje.fuente()).normalizar(mensaje);
        IngestaProductoCommand comando = new IngestaProductoCommand(
                clave(mensaje),
                normalizado.nombre(),
                normalizado.tipo(),
                normalizado.tasaInteres());

        ingestarProducto.ingestar(comando).ifPresentOrElse(
                producto -> {
                    metrics.productoCreado("kafka", producto.getTipo());
                    log.info("Producto ingestado desde {}: {}", mensaje.fuente(), producto.getId());
                },
                () -> log.info("Evento duplicado ignorado: {}", comando.claveIdempotencia()));
    }

    private static String clave(ProductoExternoMensaje mensaje) {
        return mensaje.fuente() + ":" + mensaje.idExterno();
    }
}
