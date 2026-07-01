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
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("NormalizadorPartnerFintech")
class NormalizadorPartnerFintechTest {

    private final NormalizadorPartnerFintech normalizador = new NormalizadorPartnerFintech();

    @Test
    @DisplayName("convierte la tasa de porcentaje a fracción (3.0% -> 0.03)")
    void convierteTasaAPorcentaje() {
        ProductoExternoMensaje mensaje = new ProductoExternoMensaje(
                "EXT-9", "PARTNER_FINTECH", "Cuenta Digital", "CUENTA", new BigDecimal("3.0"));

        assertThat(normalizador.normalizar(mensaje).tasaInteres()).isEqualByComparingTo("0.0300");
    }

    @ParameterizedTest
    @ValueSource(strings = {"CUENTA", "cuenta", "Cuenta"})
    @DisplayName("interpreta el tipo por nombre sin importar la caja")
    void interpretaTipoSinImportarCaja(String tipo) {
        ProductoExternoMensaje mensaje = new ProductoExternoMensaje(
                "EXT-9", "PARTNER_FINTECH", "Cuenta Digital", tipo, new BigDecimal("1.5"));

        assertThat(normalizador.normalizar(mensaje).tipo()).isEqualTo(TipoProducto.CUENTA);
    }

    @Test
    @DisplayName("rechaza un tipo desconocido")
    void rechazaTipoDesconocido() {
        ProductoExternoMensaje mensaje = new ProductoExternoMensaje(
                "EXT-9", "PARTNER_FINTECH", "Cripto", "CRIPTO", new BigDecimal("1.0"));

        assertThatThrownBy(() -> normalizador.normalizar(mensaje))
                .isInstanceOf(ProductoInvalidoException.class);
    }
}
