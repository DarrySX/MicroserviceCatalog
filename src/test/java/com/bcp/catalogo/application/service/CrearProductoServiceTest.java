package com.bcp.catalogo.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bcp.catalogo.application.port.in.CrearProductoCommand;
import com.bcp.catalogo.domain.exception.ProductoInvalidoException;
import com.bcp.catalogo.domain.model.EstadoProducto;
import com.bcp.catalogo.domain.model.Producto;
import com.bcp.catalogo.domain.model.TipoProducto;
import com.bcp.catalogo.application.port.out.ProductoRepositoryPort;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("CrearProductoService")
class CrearProductoServiceTest {

    @Mock
    private ProductoRepositoryPort productoRepository;

    @InjectMocks
    private CrearProductoService servicio;

    @Test
    @DisplayName("crea un producto ACTIVO a partir del comando y lo persiste")
    void creaYPersiste() {
        CrearProductoCommand comando =
                new CrearProductoCommand("Cuenta Sueldo", TipoProducto.CUENTA, new BigDecimal("0.03"));
        when(productoRepository.guardar(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto resultado = servicio.crear(comando);

        ArgumentCaptor<Producto> capturado = ArgumentCaptor.forClass(Producto.class);
        verify(productoRepository).guardar(capturado.capture());
        Producto persistido = capturado.getValue();
        assertThat(persistido.getNombre()).isEqualTo("Cuenta Sueldo");
        assertThat(persistido.getTipo()).isEqualTo(TipoProducto.CUENTA);
        assertThat(persistido.getTasa().valor()).isEqualByComparingTo("0.03");
        assertThat(persistido.getEstado()).isEqualTo(EstadoProducto.ACTIVO);
        assertThat(resultado).isSameAs(persistido);
    }

    @Test
    @DisplayName("no persiste nada si el comando viola una regla de negocio")
    void noPersisteComandoInvalido() {
        CrearProductoCommand comandoInvalido =
                new CrearProductoCommand("   ", TipoProducto.CUENTA, new BigDecimal("0.03"));

        assertThatThrownBy(() -> servicio.crear(comandoInvalido))
                .isInstanceOf(ProductoInvalidoException.class);

        verify(productoRepository, never()).guardar(any());
    }
}
