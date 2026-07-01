package com.bcp.catalogo.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bcp.catalogo.application.port.out.ProductoRepositoryPort;
import com.bcp.catalogo.domain.exception.ProductoNoEncontradoException;
import com.bcp.catalogo.domain.model.EstadoProducto;
import com.bcp.catalogo.domain.model.Producto;
import com.bcp.catalogo.domain.model.TasaInteres;
import com.bcp.catalogo.domain.model.TipoProducto;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("CambiarEstadoProductoService")
class CambiarEstadoProductoServiceTest {

    @Mock
    private ProductoRepositoryPort productoRepository;

    @InjectMocks
    private CambiarEstadoProductoService servicio;

    private static Producto productoActivo() {
        return Producto.crear("Cuenta Sueldo", TipoProducto.CUENTA, TasaInteres.de(new BigDecimal("0.03")));
    }

    @Test
    @DisplayName("desactivar cambia el estado a INACTIVO y persiste")
    void desactiva() {
        Producto producto = productoActivo();
        when(productoRepository.buscarPorId(producto.getId())).thenReturn(Optional.of(producto));
        when(productoRepository.guardar(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto resultado = servicio.desactivar(producto.getId());

        assertThat(resultado.getEstado()).isEqualTo(EstadoProducto.INACTIVO);
        verify(productoRepository).guardar(producto);
    }

    @Test
    @DisplayName("activar reactiva un producto inactivo y persiste")
    void activa() {
        Producto producto = productoActivo();
        producto.desactivar();
        when(productoRepository.buscarPorId(producto.getId())).thenReturn(Optional.of(producto));
        when(productoRepository.guardar(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto resultado = servicio.activar(producto.getId());

        assertThat(resultado.getEstado()).isEqualTo(EstadoProducto.ACTIVO);
        verify(productoRepository).guardar(producto);
    }

    @Test
    @DisplayName("lanza ProductoNoEncontradoException y no persiste si el producto no existe")
    void fallaSiNoExiste() {
        UUID id = UUID.randomUUID();
        when(productoRepository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.desactivar(id))
                .isInstanceOf(ProductoNoEncontradoException.class);

        verify(productoRepository, never()).guardar(any());
    }
}
