package com.bcp.catalogo.infrastructure.adapter.in.messaging.normalizacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("NormalizadorProductoResolver")
class NormalizadorProductoResolverTest {

    private final NormalizadorProductoResolver resolver = new NormalizadorProductoResolver(
            List.of(new NormalizadorCoreBancario(), new NormalizadorPartnerFintech()));

    @Test
    @DisplayName("resuelve la estrategia correcta según la fuente")
    void resuelvePorFuente() {
        assertThat(resolver.resolver("CORE_BANCARIO")).isInstanceOf(NormalizadorCoreBancario.class);
        assertThat(resolver.resolver("PARTNER_FINTECH")).isInstanceOf(NormalizadorPartnerFintech.class);
    }

    @Test
    @DisplayName("resuelve sin importar la caja de la fuente")
    void resuelveSinImportarCaja() {
        assertThat(resolver.resolver("core_bancario")).isInstanceOf(NormalizadorCoreBancario.class);
    }

    @Test
    @DisplayName("lanza FuenteNoSoportadaException para una fuente desconocida")
    void fuenteDesconocida() {
        assertThatThrownBy(() -> resolver.resolver("SISTEMA_MISTERIOSO"))
                .isInstanceOf(FuenteNoSoportadaException.class)
                .hasMessageContaining("SISTEMA_MISTERIOSO");
    }
}
