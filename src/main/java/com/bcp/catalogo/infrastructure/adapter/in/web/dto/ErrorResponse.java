package com.bcp.catalogo.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;

/**
 * Cuerpo de error uniforme para todo el API. Garantiza que cualquier fallo se
 * devuelva con la misma forma (código + mensaje), facilitando el consumo.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorResponse(
        Instant timestamp,
        int estado,
        String error,
        String mensaje,
        String ruta,
        List<String> detalles) {

    public static ErrorResponse de(int estado, String error, String mensaje, String ruta) {
        return new ErrorResponse(Instant.now(), estado, error, mensaje, ruta, List.of());
    }

    public static ErrorResponse de(int estado, String error, String mensaje, String ruta, List<String> detalles) {
        return new ErrorResponse(Instant.now(), estado, error, mensaje, ruta, detalles);
    }
}
