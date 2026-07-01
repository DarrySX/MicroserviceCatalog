package com.bcp.catalogo.infrastructure.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Cliente HTTP hacia el servicio externo de tasas. Con timeouts explícitos: sin
 * ellos, una dependencia lenta podría agotar los hilos; combinados con el Circuit
 * Breaker, garantizan que un fallo se detecte y degrade con rapidez.
 */
@Configuration
public class RestClientConfig {

    @Bean
    RestClient servicioTasasRestClient(@Value("${servicio.tasas.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(2));
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
