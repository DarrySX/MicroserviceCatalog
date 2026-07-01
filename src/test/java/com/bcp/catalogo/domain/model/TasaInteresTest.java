package com.bcp.catalogo.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.bcp.catalogo.domain.exception.ProductoInvalidoException;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("TasaInteres (value object)")
class TasaInteresTest {

    @Test
    @DisplayName("acepta una tasa válida dentro del rango [0, 1]")
    void creaTasaValida() {
        TasaInteres tasa = TasaInteres.de(new BigDecimal("0.03"));

        assertThat(tasa.valor()).isEqualByComparingTo("0.03");
    }

    @Test
    @DisplayName("acepta los extremos del rango: 0% y 100%")
    void aceptaLosExtremos() {
        assertThat(TasaInteres.de(BigDecimal.ZERO).valor()).isEqualByComparingTo("0");
        assertThat(TasaInteres.de(BigDecimal.ONE).valor()).isEqualByComparingTo("1");
    }

    @Test
    @DisplayName("rechaza una tasa nula")
    void rechazaTasaNula() {
        assertThatThrownBy(() -> TasaInteres.de(null))
                .isInstanceOf(ProductoInvalidoException.class)
                .hasMessageContaining("obligatoria");
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "-1"})
    @DisplayName("rechaza una tasa negativa")
    void rechazaTasaNegativa(String valor) {
        assertThatThrownBy(() -> TasaInteres.de(new BigDecimal(valor)))
                .isInstanceOf(ProductoInvalidoException.class)
                .hasMessageContaining("negativa");
    }

    @ParameterizedTest
    @ValueSource(strings = {"1.01", "2"})
    @DisplayName("rechaza una tasa mayor al 100%")
    void rechazaTasaMayorAlMaximo(String valor) {
        assertThatThrownBy(() -> TasaInteres.de(new BigDecimal(valor)))
                .isInstanceOf(ProductoInvalidoException.class)
                .hasMessageContaining("100%");
    }
}
