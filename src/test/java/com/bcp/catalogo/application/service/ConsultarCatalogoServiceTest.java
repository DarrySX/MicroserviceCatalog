package com.bcp.catalogo.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.bcp.catalogo.application.port.out.ProductoRepositoryPort;
import com.bcp.catalogo.domain.exception.ProductoNoEncontradoException;
import com.bcp.catalogo.domain.model.Producto;
import com.bcp.catalogo.domain.model.TasaInteres;
import com.bcp.catalogo.domain.model.TipoProducto;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("ConsultarCatalogoService")
class ConsultarCatalogoServiceTest {

    @Mock
    private ProductoRepositoryPort productoRepository;

    @InjectMocks
    private ConsultarCatalogoService servicio;

    private static Producto unProducto() {
        return Producto.crear("Cuenta Sueldo", TipoProducto.CUENTA, TasaInteres.de(new BigDecimal("0.03")));
    }

    @Test
    @DisplayName("listar devuelve todos los productos del puerto")
    void listaTodos() {
        List<Producto> productos = List.of(unProducto(), unProducto());
        when(productoRepository.listarTodos()).thenReturn(productos);

        assertThat(servicio.listar()).hasSize(2).containsExactlyElementsOf(productos);
    }

    @Test
    @DisplayName("buscarPorId devuelve el producto cuando existe")
    void devuelveProductoExistente() {
        Producto producto = unProducto();
        when(productoRepository.buscarPorId(producto.getId())).thenReturn(Optional.of(producto));

        assertThat(servicio.buscarPorId(producto.getId())).isSameAs(producto);
    }

    @Test
    @DisplayName("buscarPorId lanza ProductoNoEncontradoException cuando no existe")
    void lanzaCuandoNoExiste() {
        UUID id = UUID.randomUUID();
        when(productoRepository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.buscarPorId(id))
                .isInstanceOf(ProductoNoEncontradoException.class)
                .hasMessageContaining(id.toString());
    }
}
