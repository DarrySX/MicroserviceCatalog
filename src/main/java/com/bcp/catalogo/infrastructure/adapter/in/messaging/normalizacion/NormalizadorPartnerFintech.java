package com.bcp.catalogo.infrastructure.adapter.in.messaging.normalizacion;

import com.bcp.catalogo.domain.exception.ProductoInvalidoException;
import com.bcp.catalogo.domain.model.TipoProducto;
import com.bcp.catalogo.infrastructure.adapter.in.messaging.dto.ProductoExternoMensaje;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

/**
 * Normaliza productos de un partner fintech, que nombra el tipo con el nombre del
 * enum (en cualquier caja) y expresa la tasa como porcentaje (3.0 = 3%), por lo
 * que hay que dividir entre 100 para llevarla a fracción.
 */
@Component
public class NormalizadorPartnerFintech implements NormalizadorProductoStrategy {

    public static final String FUENTE = "PARTNER_FINTECH";

    private static final BigDecimal CIEN = new BigDecimal("100");

    @Override
    public String fuenteSoportada() {
        return FUENTE;
    }

    @Override
    public ProductoNormalizado normalizar(ProductoExternoMensaje mensaje) {
        TipoProducto tipo = interpretarTipo(mensaje.tipo());
        BigDecimal tasaFraccion = mensaje.tasa() == null
                ? null
                : mensaje.tasa().divide(CIEN, 4, RoundingMode.HALF_UP);
        return new ProductoNormalizado(mensaje.nombre(), tipo, tasaFraccion);
    }

    private static TipoProducto interpretarTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            throw new ProductoInvalidoException("El partner fintech no envió el tipo de producto");
        }
        try {
            return TipoProducto.valueOf(tipo.strip().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ProductoInvalidoException("Tipo de producto desconocido del partner: " + tipo);
        }
    }
}
