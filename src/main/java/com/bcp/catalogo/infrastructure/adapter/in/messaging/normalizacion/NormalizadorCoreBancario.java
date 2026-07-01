package com.bcp.catalogo.infrastructure.adapter.in.messaging.normalizacion;

import com.bcp.catalogo.domain.exception.ProductoInvalidoException;
import com.bcp.catalogo.domain.model.TipoProducto;
import com.bcp.catalogo.infrastructure.adapter.in.messaging.dto.ProductoExternoMensaje;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Normaliza productos del core bancario legado, que codifica el tipo con números
 * ("01", "02"...) y ya expresa la tasa como fracción (0.03 = 3%).
 */
@Component
public class NormalizadorCoreBancario implements NormalizadorProductoStrategy {

    public static final String FUENTE = "CORE_BANCARIO";

    private static final Map<String, TipoProducto> TIPOS_POR_CODIGO = Map.of(
            "01", TipoProducto.CUENTA,
            "02", TipoProducto.TARJETA,
            "03", TipoProducto.PRESTAMO,
            "04", TipoProducto.SEGURO);

    @Override
    public String fuenteSoportada() {
        return FUENTE;
    }

    @Override
    public ProductoNormalizado normalizar(ProductoExternoMensaje mensaje) {
        TipoProducto tipo = TIPOS_POR_CODIGO.get(mensaje.tipo());
        if (tipo == null) {
            throw new ProductoInvalidoException(
                    "Código de tipo desconocido para el core bancario: " + mensaje.tipo());
        }
        return new ProductoNormalizado(mensaje.nombre(), tipo, mensaje.tasa());
    }
}
