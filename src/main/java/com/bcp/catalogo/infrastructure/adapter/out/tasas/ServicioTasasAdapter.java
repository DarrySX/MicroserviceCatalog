package com.bcp.catalogo.infrastructure.adapter.out.tasas;

import com.bcp.catalogo.application.port.out.TasaReferenciaPort;
import com.bcp.catalogo.domain.model.TipoProducto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.math.BigDecimal;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Adaptador de salida hacia el servicio externo de tasas, protegido con Resilience4j.
 *
 * <ul>
 *   <li>{@code @Retry}: reintenta ante fallos transitorios de red o 5xx.</li>
 *   <li>{@code @CircuitBreaker}: si los fallos superan el umbral, abre el circuito y
 *       deja de llamar al servicio caído, evitando fallos en cascada.</li>
 *   <li>{@code fallback}: degrada con gracia devolviendo una tasa por defecto
 *       (valor cacheado por tipo) en lugar de propagar el error.</li>
 * </ul>
 *
 * El orden de aspectos (configurado en application.yml) hace que el Circuit Breaker
 * envuelva al Retry: se reintenta y, solo al agotarse, el circuito registra el fallo.
 */
@Component
public class ServicioTasasAdapter implements TasaReferenciaPort {

    private static final Logger log = LoggerFactory.getLogger(ServicioTasasAdapter.class);

    static final String INSTANCIA = "servicioTasas";

    /** Tasas de referencia cacheadas por tipo, usadas como degradación ante caída del servicio. */
    static final Map<TipoProducto, BigDecimal> TASAS_POR_DEFECTO = Map.of(
            TipoProducto.CUENTA, new BigDecimal("0.0200"),
            TipoProducto.TARJETA, new BigDecimal("0.4000"),
            TipoProducto.PRESTAMO, new BigDecimal("0.3500"),
            TipoProducto.SEGURO, new BigDecimal("0.0500"));

    static final BigDecimal TASA_POR_DEFECTO_GENERICA = new BigDecimal("0.1000");

    private final RestClient restClient;

    public ServicioTasasAdapter(@Qualifier("servicioTasasRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    @Retry(name = INSTANCIA)
    @CircuitBreaker(name = INSTANCIA, fallbackMethod = "tasaPorDefecto")
    public BigDecimal obtenerTasaDeReferencia(TipoProducto tipo) {
        TasaExternaResponse respuesta = restClient.get()
                .uri("/tasas/{tipo}", tipo.name())
                .retrieve()
                .body(TasaExternaResponse.class);
        if (respuesta == null || respuesta.tasaReferencia() == null) {
            throw new IllegalStateException("El servicio de tasas devolvió una respuesta vacía");
        }
        return respuesta.tasaReferencia();
    }

    /**
     * Método de fallback: misma firma que el protegido más el {@link Throwable}.
     * Se invoca cuando se agotan los reintentos o el circuito está abierto.
     */
    @SuppressWarnings("unused")
    private BigDecimal tasaPorDefecto(TipoProducto tipo, Throwable causa) {
        log.warn("Servicio de tasas no disponible para {} ({}). Se usa la tasa por defecto.",
                tipo, causa.toString());
        return valorPorDefecto(tipo);
    }

    static BigDecimal valorPorDefecto(TipoProducto tipo) {
        return TASAS_POR_DEFECTO.getOrDefault(tipo, TASA_POR_DEFECTO_GENERICA);
    }
}
