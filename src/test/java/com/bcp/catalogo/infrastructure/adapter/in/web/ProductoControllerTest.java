package com.bcp.catalogo.infrastructure.adapter.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bcp.catalogo.application.port.in.CambiarEstadoProductoUseCase;
import com.bcp.catalogo.application.port.in.ConsultarCatalogoUseCase;
import com.bcp.catalogo.application.port.in.CrearProductoCommand;
import com.bcp.catalogo.application.port.in.CrearProductoUseCase;
import com.bcp.catalogo.domain.exception.ProductoNoEncontradoException;
import com.bcp.catalogo.domain.model.EstadoProducto;
import com.bcp.catalogo.domain.model.Producto;
import com.bcp.catalogo.domain.model.TasaInteres;
import com.bcp.catalogo.domain.model.TipoProducto;
import com.bcp.catalogo.infrastructure.observability.CatalogoMetrics;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductoController.class)
@AutoConfigureMockMvc(addFilters = false) // la seguridad se prueba aparte (FASE 7)
@DisplayName("ProductoController (web)")
class ProductoControllerTest {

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

    private static Producto productoConId(UUID id, EstadoProducto estado) {
        return Producto.reconstituir(id, "Cuenta Sueldo", TipoProducto.CUENTA,
                TasaInteres.de(new BigDecimal("0.03")), estado);
    }

    @Test
    @DisplayName("POST crea un producto y devuelve 201 con Location y cuerpo")
    void creaProducto() throws Exception {
        UUID id = UUID.randomUUID();
        when(crearProducto.crear(any(CrearProductoCommand.class)))
                .thenReturn(productoConId(id, EstadoProducto.ACTIVO));

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Cuenta Sueldo","tipo":"CUENTA","tasaInteres":0.03}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/productos/" + id))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.nombre").value("Cuenta Sueldo"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    @DisplayName("POST con nombre en blanco devuelve 400 con detalles de validación")
    void rechazaRequestInvalido() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"  ","tipo":"CUENTA","tasaInteres":0.03}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.detalles").isNotEmpty());
    }

    @Test
    @DisplayName("POST con tipo inexistente devuelve 400")
    void rechazaTipoInvalido() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Cuenta","tipo":"CRIPTO","tasaInteres":0.03}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET lista todos los productos")
    void listaProductos() throws Exception {
        when(consultarCatalogo.listar())
                .thenReturn(List.of(productoConId(UUID.randomUUID(), EstadoProducto.ACTIVO)));

        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].tipo").value("CUENTA"));
    }

    @Test
    @DisplayName("GET por id devuelve 404 cuando no existe")
    void devuelve404SiNoExiste() throws Exception {
        UUID id = UUID.randomUUID();
        when(consultarCatalogo.buscarPorId(id)).thenThrow(new ProductoNoEncontradoException(id));

        mockMvc.perform(get("/api/v1/productos/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.estado").value(404));
    }

    @Test
    @DisplayName("PATCH desactivar devuelve el producto en estado INACTIVO")
    void desactivaProducto() throws Exception {
        UUID id = UUID.randomUUID();
        when(cambiarEstado.desactivar(id)).thenReturn(productoConId(id, EstadoProducto.INACTIVO));

        mockMvc.perform(patch("/api/v1/productos/{id}/desactivar", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("INACTIVO"));
    }
}
