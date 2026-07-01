package com.bcp.catalogo.infrastructure.adapter.in.messaging.normalizacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.bcp.catalogo.domain.exception.ProductoInvalidoException;
import com.bcp.catalogo.domain.model.TipoProducto;
import com.bcp.catalogo.infrastructure.adapter.in.messaging.dto.ProductoExternoMensaje;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("NormalizadorCoreBancario")
class NormalizadorCoreBancarioTest {

    private final NormalizadorCoreBancario normalizador = new NormalizadorCoreBancario();

    @ParameterizedTest
    @CsvSource({"01,CUENTA", "02,TARJETA", "03,PRESTAMO", "04,SEGURO"})
    @DisplayName("traduce los códigos numéricos de tipo al enum del dominio")
    void traduceCodigos(String codigo, TipoProducto esperado) {
        ProductoExternoMensaje mensaje = new ProductoExternoMensaje(
                "EXT-1", "CORE_BANCARIO", "Producto", codigo, new BigDecimal("0.03"));

        ProductoNormalizado resultado = normalizador.normalizar(mensaje);

        assertThat(resultado.tipo()).isEqualTo(esperado);
    }

    @Test
    @DisplayName("conserva la tasa como fracción (ya viene en esa escala)")
    void conservaLaTasa() {
        ProductoExternoMensaje mensaje = new ProductoExternoMensaje(
                "EXT-1", "CORE_BANCARIO", "Cuenta", "01", new BigDecimal("0.0350"));

        assertThat(normalizador.normalizar(mensaje).tasaInteres()).isEqualByComparingTo("0.0350");
    }

    @Test
    @DisplayName("rechaza un código de tipo desconocido")
    void rechazaCodigoDesconocido() {
        ProductoExternoMensaje mensaje = new ProductoExternoMensaje(
                "EXT-1", "CORE_BANCARIO", "Cuenta", "99", new BigDecimal("0.03"));

        assertThatThrownBy(() -> normalizador.normalizar(mensaje))
                .isInstanceOf(ProductoInvalidoException.class)
                .hasMessageContaining("99");
    }
}
