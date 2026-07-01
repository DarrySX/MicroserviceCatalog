package com.bcp.catalogo.infrastructure.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.bcp.catalogo.domain.model.EstadoProducto;
import com.bcp.catalogo.domain.model.Producto;
import com.bcp.catalogo.domain.model.TasaInteres;
import com.bcp.catalogo.domain.model.TipoProducto;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Prueba de integración del adaptador de persistencia contra un PostgreSQL real
 * (Testcontainers) con el esquema aplicado por Flyway. Verifica el mapeo
 * dominio↔entidad de ida y vuelta, sin mocks de infraestructura.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(ProductoPersistenceAdapter.class)
@Testcontainers
@DisplayName("ProductoPersistenceAdapter (integración)")
class ProductoPersistenceAdapterIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private ProductoPersistenceAdapter adapter;

    @Test
    @DisplayName("guarda un producto y lo recupera por id con todos sus datos")
    void guardaYRecupera() {
        Producto producto = Producto.crear("Cuenta Sueldo", TipoProducto.CUENTA,
                TasaInteres.de(new BigDecimal("0.0350")));

        adapter.guardar(producto);
        Producto recuperado = adapter.buscarPorId(producto.getId()).orElseThrow();

        assertThat(recuperado.getId()).isEqualTo(producto.getId());
        assertThat(recuperado.getNombre()).isEqualTo("Cuenta Sueldo");
        assertThat(recuperado.getTipo()).isEqualTo(TipoProducto.CUENTA);
        assertThat(recuperado.getTasa().valor()).isEqualByComparingTo("0.0350");
        assertThat(recuperado.getEstado()).isEqualTo(EstadoProducto.ACTIVO);
    }

    @Test
    @DisplayName("persiste el cambio de estado a INACTIVO")
    void persisteCambioDeEstado() {
        Producto producto = Producto.crear("Tarjeta Oro", TipoProducto.TARJETA,
                TasaInteres.de(new BigDecimal("0.1200")));
        adapter.guardar(producto);

        producto.desactivar();
        adapter.guardar(producto);

        Producto recuperado = adapter.buscarPorId(producto.getId()).orElseThrow();
        assertThat(recuperado.getEstado()).isEqualTo(EstadoProducto.INACTIVO);
    }

    @Test
    @DisplayName("buscarPorId devuelve vacío cuando el producto no existe")
    void devuelveVacioSiNoExiste() {
        assertThat(adapter.buscarPorId(UUID.randomUUID())).isEmpty();
    }

    @Test
    @DisplayName("listarTodos devuelve los productos persistidos")
    void listaTodos() {
        adapter.guardar(Producto.crear("Préstamo Personal", TipoProducto.PRESTAMO,
                TasaInteres.de(new BigDecimal("0.4500"))));

        assertThat(adapter.listarTodos()).extracting(Producto::getTipo).contains(TipoProducto.PRESTAMO);
    }
}
