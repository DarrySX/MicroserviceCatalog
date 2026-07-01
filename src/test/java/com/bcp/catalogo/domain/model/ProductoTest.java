package com.bcp.catalogo.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.bcp.catalogo.domain.exception.ProductoInvalidoException;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Producto (entidad de dominio)")
class ProductoTest {

    private static TasaInteres tasaValida() {
        return TasaInteres.de(new BigDecimal("0.03"));
    }

    @Nested
    @DisplayName("Creación")
    class Creacion {

        @Test
        @DisplayName("un producto nuevo nace ACTIVO y con id e invariantes válidas")
        void creaProductoActivo() {
            Producto producto = Producto.crear("Cuenta Sueldo", TipoProducto.CUENTA, tasaValida());

            assertThat(producto.getId()).isNotNull();
            assertThat(producto.getNombre()).isEqualTo("Cuenta Sueldo");
            assertThat(producto.getTipo()).isEqualTo(TipoProducto.CUENTA);
            assertThat(producto.getEstado()).isEqualTo(EstadoProducto.ACTIVO);
            assertThat(producto.estaActivo()).isTrue();
        }

        @Test
        @DisplayName("recorta los espacios sobrantes del nombre")
        void recortaNombre() {
            Producto producto = Producto.crear("  Tarjeta Oro  ", TipoProducto.TARJETA, tasaValida());

            assertThat(producto.getNombre()).isEqualTo("Tarjeta Oro");
        }

        @Test
        @DisplayName("rechaza un nombre vacío o en blanco")
        void rechazaNombreVacio() {
            assertThatThrownBy(() -> Producto.crear("   ", TipoProducto.CUENTA, tasaValida()))
                    .isInstanceOf(ProductoInvalidoException.class)
                    .hasMessageContaining("nombre");
        }

        @Test
        @DisplayName("rechaza un nombre que supera la longitud máxima")
        void rechazaNombreDemasiadoLargo() {
            String nombreLargo = "a".repeat(101);

            assertThatThrownBy(() -> Producto.crear(nombreLargo, TipoProducto.CUENTA, tasaValida()))
                    .isInstanceOf(ProductoInvalidoException.class)
                    .hasMessageContaining("caracteres");
        }

        @Test
        @DisplayName("rechaza un tipo nulo")
        void rechazaTipoNulo() {
            assertThatThrownBy(() -> Producto.crear("Cuenta", null, tasaValida()))
                    .isInstanceOf(ProductoInvalidoException.class)
                    .hasMessageContaining("tipo");
        }

        @Test
        @DisplayName("rechaza una tasa nula")
        void rechazaTasaNula() {
            assertThatThrownBy(() -> Producto.crear("Cuenta", TipoProducto.CUENTA, null))
                    .isInstanceOf(ProductoInvalidoException.class)
                    .hasMessageContaining("tasa");
        }
    }

    @Nested
    @DisplayName("Transiciones de estado")
    class Transiciones {

        @Test
        @DisplayName("desactivar deja el producto INACTIVO")
        void desactivaProductoActivo() {
            Producto producto = Producto.crear("Cuenta Sueldo", TipoProducto.CUENTA, tasaValida());

            producto.desactivar();

            assertThat(producto.getEstado()).isEqualTo(EstadoProducto.INACTIVO);
            assertThat(producto.estaActivo()).isFalse();
        }

        @Test
        @DisplayName("desactivar un producto ya inactivo es una transición inválida")
        void noPuedeDesactivarDosVeces() {
            Producto producto = Producto.crear("Cuenta Sueldo", TipoProducto.CUENTA, tasaValida());
            producto.desactivar();

            assertThatThrownBy(producto::desactivar)
                    .isInstanceOf(ProductoInvalidoException.class)
                    .hasMessageContaining("inactivo");
        }

        @Test
        @DisplayName("activar reactiva un producto inactivo")
        void reactivaProductoInactivo() {
            Producto producto = Producto.crear("Cuenta Sueldo", TipoProducto.CUENTA, tasaValida());
            producto.desactivar();

            producto.activar();

            assertThat(producto.getEstado()).isEqualTo(EstadoProducto.ACTIVO);
        }

        @Test
        @DisplayName("activar un producto ya activo es una transición inválida")
        void noPuedeActivarDosVeces() {
            Producto producto = Producto.crear("Cuenta Sueldo", TipoProducto.CUENTA, tasaValida());

            assertThatThrownBy(producto::activar)
                    .isInstanceOf(ProductoInvalidoException.class)
                    .hasMessageContaining("activo");
        }
    }

    @Nested
    @DisplayName("Identidad")
    class Identidad {

        @Test
        @DisplayName("dos productos con el mismo id son iguales aunque cambie su estado")
        void igualdadPorId() {
            UUID id = UUID.randomUUID();
            Producto uno = Producto.reconstituir(id, "Cuenta", TipoProducto.CUENTA, tasaValida(),
                    EstadoProducto.ACTIVO);
            Producto dos = Producto.reconstituir(id, "Cuenta", TipoProducto.CUENTA, tasaValida(),
                    EstadoProducto.INACTIVO);

            assertThat(uno).isEqualTo(dos);
            assertThat(uno).hasSameHashCodeAs(dos);
        }

        @Test
        @DisplayName("dos productos con distinto id no son iguales")
        void desigualdadPorId() {
            Producto uno = Producto.crear("Cuenta", TipoProducto.CUENTA, tasaValida());
            Producto dos = Producto.crear("Cuenta", TipoProducto.CUENTA, tasaValida());

            assertThat(uno).isNotEqualTo(dos);
        }
    }
}
