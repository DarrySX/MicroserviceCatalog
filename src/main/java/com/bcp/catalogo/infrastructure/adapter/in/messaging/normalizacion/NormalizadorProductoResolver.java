package com.bcp.catalogo.infrastructure.adapter.in.messaging.normalizacion;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Selecciona la estrategia de normalización según la fuente del mensaje. Spring
 * inyecta todas las {@link NormalizadorProductoStrategy} existentes, así que al
 * agregar una nueva fuente basta con crear su {@code @Component}: este resolver la
 * registra sin cambios (OCP).
 */
@Component
public class NormalizadorProductoResolver {

    private final Map<String, NormalizadorProductoStrategy> porFuente;

    public NormalizadorProductoResolver(List<NormalizadorProductoStrategy> estrategias) {
        this.porFuente = estrategias.stream().collect(Collectors.toMap(
                estrategia -> normalizarClave(estrategia.fuenteSoportada()),
                Function.identity()));
    }

    public NormalizadorProductoStrategy resolver(String fuente) {
        NormalizadorProductoStrategy estrategia = porFuente.get(normalizarClave(fuente));
        if (estrategia == null) {
            throw new FuenteNoSoportadaException(fuente);
        }
        return estrategia;
    }

    private static String normalizarClave(String fuente) {
        return fuente == null ? "" : fuente.strip().toUpperCase(Locale.ROOT);
    }
}
