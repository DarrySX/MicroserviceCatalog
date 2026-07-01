package com.bcp.catalogo.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bcp.catalogo.application.port.in.IngestaProductoCommand;
import com.bcp.catalogo.application.port.out.ProductoRepositoryPort;
import com.bcp.catalogo.application.port.out.RegistroEventosPort;
import com.bcp.catalogo.domain.model.Producto;
import com.bcp.catalogo.domain.model.TipoProducto;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("IngestarProductoService (idempotencia)")
class IngestarProductoServiceTest {

    @Mock
    private ProductoRepositoryPort productoRepository;

    @Mock
    private RegistroEventosPort registroEventos;

    @InjectMocks
    private IngestarProductoService servicio;

    private static IngestaProductoCommand comando() {
        return new IngestaProductoCommand("CORE_BANCARIO:EXT-1", "Cuenta Sueldo",
                TipoProducto.CUENTA, new BigDecimal("0.03"));
    }

    @Test
    @DisplayName("un evento nuevo crea el producto, lo persiste y registra la clave")
    void ingestaEventoNuevo() {
        IngestaProductoCommand comando = comando();
        when(registroEventos.yaProcesado(comando.claveIdempotencia())).thenReturn(false);
        when(productoRepository.guardar(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<Producto> resultado = servicio.ingestar(comando);

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getNombre()).isEqualTo("Cuenta Sueldo");
        verify(productoRepository).guardar(any(Producto.class));
        verify(registroEventos).registrar(comando.claveIdempotencia());
    }

    @Test
    @DisplayName("un evento duplicado se ignora: no persiste ni vuelve a registrar")
    void ignoraEventoDuplicado() {
        IngestaProductoCommand comando = comando();
        when(registroEventos.yaProcesado(comando.claveIdempotencia())).thenReturn(true);

        Optional<Producto> resultado = servicio.ingestar(comando);

        assertThat(resultado).isEmpty();
        verify(productoRepository, never()).guardar(any());
        verify(registroEventos, never()).registrar(any());
    }
}
