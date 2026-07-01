package com.bcp.catalogo.infrastructure.adapter.in.web;

import com.bcp.catalogo.application.port.in.ConsultarTasaReferenciaUseCase;
import com.bcp.catalogo.domain.model.TipoProducto;
import com.bcp.catalogo.infrastructure.adapter.in.web.dto.TasaReferenciaResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone la consulta de tasa de referencia por tipo de producto. Detrás, la llamada
 * al servicio externo está protegida con Circuit Breaker: si el servicio cae, este
 * endpoint sigue respondiendo con la tasa por defecto (degradación con gracia).
 */
@RestController
@RequestMapping("/api/v1/tasas")
public class TasaController {

    private final ConsultarTasaReferenciaUseCase consultarTasaReferencia;

    public TasaController(ConsultarTasaReferenciaUseCase consultarTasaReferencia) {
        this.consultarTasaReferencia = consultarTasaReferencia;
    }

    @GetMapping("/{tipo}")
    public TasaReferenciaResponse porTipo(@PathVariable TipoProducto tipo) {
        return new TasaReferenciaResponse(tipo, consultarTasaReferencia.consultarPorTipo(tipo));
    }
}
