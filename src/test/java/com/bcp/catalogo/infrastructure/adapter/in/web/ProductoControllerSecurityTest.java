package com.bcp.catalogo.infrastructure.adapter.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bcp.catalogo.application.port.in.CambiarEstadoProductoUseCase;
import com.bcp.catalogo.application.port.in.ConsultarCatalogoUseCase;
import com.bcp.catalogo.application.port.in.CrearProductoCommand;
import com.bcp.catalogo.application.port.in.CrearProductoUseCase;
import com.bcp.catalogo.domain.model.Producto;
import com.bcp.catalogo.domain.model.TasaInteres;
import com.bcp.catalogo.domain.model.TipoProducto;
import com.bcp.catalogo.infrastructure.config.security.SecurityConfig;
import com.bcp.catalogo.infrastructure.observability.CatalogoMetrics;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifica las reglas de autorización del catálogo con la cadena de seguridad real:
 * sin token → 401, con rol insuficiente → 403, con rol ADMIN → permitido.
 */
@WebMvcTest(ProductoController.class)
@Import(SecurityConfig.class)
@DisplayName("ProductoController (seguridad)")
class ProductoControllerSecurityTest {

    private static final String CUERPO_VALIDO = """
            {"nombre":"Cuenta Sueldo","tipo":"CUENTA","tasaInteres":0.03}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CrearProductoUseCase crearProducto;

    @MockitoBean
    private ConsultarCatalogoUseCase consultarCatalogo;

    @MockitoBean
    private CambiarEstadoProductoUseCase cambiarEstado;

    @MockitoBean
    private CatalogoMetrics metrics;

    @Test
    @DisplayName("POST sin token devuelve 401")
    void postSinTokenNoAutorizado() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUERPO_VALIDO))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST con rol USER devuelve 403 (rol insuficiente)")
    void postConRolInsuficienteProhibido() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUERPO_VALIDO))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST con rol ADMIN crea el producto (201)")
    void postConAdminPermitido() throws Exception {
        when(crearProducto.crear(any(CrearProductoCommand.class))).thenReturn(
                Producto.crear("Cuenta Sueldo", TipoProducto.CUENTA, TasaInteres.de(new BigDecimal("0.03"))));

        mockMvc.perform(post("/api/v1/productos")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUERPO_VALIDO))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("GET sin token devuelve 401")
    void getSinTokenNoAutorizado() throws Exception {
        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET con rol USER está permitido (lectura autenticada)")
    void getConUsuarioAutenticadoPermitido() throws Exception {
        when(consultarCatalogo.listar()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/productos")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isOk());
    }
}
