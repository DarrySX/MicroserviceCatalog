package com.bcp.catalogo.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.bcp.catalogo.application.port.out.TasaReferenciaPort;
import com.bcp.catalogo.domain.model.TipoProducto;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("ConsultarTasaReferenciaService")
class ConsultarTasaReferenciaServiceTest {

    @Mock
    private TasaReferenciaPort tasaReferencia;

    @InjectMocks
    private ConsultarTasaReferenciaService servicio;

    @Test
    @DisplayName("delega la consulta en el puerto de tasa de referencia")
    void delegaEnElPuerto() {
        when(tasaReferencia.obtenerTasaDeReferencia(TipoProducto.PRESTAMO))
                .thenReturn(new BigDecimal("0.42"));

        assertThat(servicio.consultarPorTipo(TipoProducto.PRESTAMO)).isEqualByComparingTo("0.42");
    }
}
