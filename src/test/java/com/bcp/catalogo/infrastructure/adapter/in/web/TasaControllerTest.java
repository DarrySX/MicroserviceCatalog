package com.bcp.catalogo.infrastructure.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bcp.catalogo.application.port.in.ConsultarTasaReferenciaUseCase;
import com.bcp.catalogo.domain.model.TipoProducto;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TasaController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("TasaController (web)")
class TasaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsultarTasaReferenciaUseCase consultarTasaReferencia;

    @Test
    @DisplayName("GET por tipo devuelve la tasa de referencia")
    void devuelveTasaPorTipo() throws Exception {
        when(consultarTasaReferencia.consultarPorTipo(TipoProducto.PRESTAMO))
                .thenReturn(new BigDecimal("0.3500"));

        mockMvc.perform(get("/api/v1/tasas/{tipo}", "PRESTAMO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("PRESTAMO"))
                .andExpect(jsonPath("$.tasaReferencia").value(0.3500));
    }
}
