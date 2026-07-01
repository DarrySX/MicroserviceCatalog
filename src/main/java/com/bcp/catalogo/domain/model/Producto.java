package com.bcp.catalogo.domain.model;

import com.bcp.catalogo.domain.exception.ProductoInvalidoException;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidad raíz del dominio: un producto financiero del catálogo.
 *
 * <p>Encapsula sus reglas de negocio: no puede existir en un estado inválido
 * (el constructor valida las invariantes) y las transiciones de estado se hacen
 * a través de métodos con intención ({@link #activar()}, {@link #desactivar()}),
 * nunca con setters. Es Java puro: no conoce Spring, JPA ni ninguna tecnología.</p>
 *
 * <p>Su identidad es el {@code id}: dos productos son iguales si comparten id,
 * independientemente de sus demás atributos.</p>
 */
public final class Producto {

    private static final int NOMBRE_LONGITUD_MAXIMA = 100;

    private final UUID id;
    private final String nombre;
    private final TipoProducto tipo;
    private final TasaInteres tasa;
    private EstadoProducto estado;

    private Producto(UUID id, String nombre, TipoProducto tipo, TasaInteres tasa, EstadoProducto estado) {
        this.id = Objects.requireNonNull(id, "El id del producto es obligatorio");
        this.nombre = validarNombre(nombre);
        this.tipo = requerir(tipo, "El tipo de producto es obligatorio");
        this.tasa = requerir(tasa, "La tasa de interés es obligatoria");
        this.estado = requerir(estado, "El estado del producto es obligatorio");
    }

    /**
     * Crea un producto nuevo. Nace ACTIVO y con una identidad recién generada;
     * la identidad no depende de la base de datos (regla de dependencia hacia el centro).
     */
    public static Producto crear(String nombre, TipoProducto tipo, TasaInteres tasa) {
        return new Producto(UUID.randomUUID(), nombre, tipo, tasa, EstadoProducto.ACTIVO);
    }

    /**
     * Reconstituye un producto ya existente (ej. al leerlo de persistencia),
     * preservando su id y su estado. No debe usarse para altas.
     */
    public static Producto reconstituir(UUID id, String nombre, TipoProducto tipo,
                                        TasaInteres tasa, EstadoProducto estado) {
        return new Producto(id, nombre, tipo, tasa, estado);
    }

    /** Desactiva el producto. Falla si ya estaba inactivo (transición inválida). */
    public void desactivar() {
        if (estado == EstadoProducto.INACTIVO) {
            throw new ProductoInvalidoException("El producto ya se encuentra inactivo");
        }
        this.estado = EstadoProducto.INACTIVO;
    }

    /** Reactiva el producto. Falla si ya estaba activo (transición inválida). */
    public void activar() {
        if (estado == EstadoProducto.ACTIVO) {
            throw new ProductoInvalidoException("El producto ya se encuentra activo");
        }
        this.estado = EstadoProducto.ACTIVO;
    }

    public boolean estaActivo() {
        return estado == EstadoProducto.ACTIVO;
    }

    private static String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ProductoInvalidoException("El nombre del producto es obligatorio");
        }
        String limpio = nombre.strip();
        if (limpio.length() > NOMBRE_LONGITUD_MAXIMA) {
            throw new ProductoInvalidoException(
                    "El nombre del producto no puede superar los " + NOMBRE_LONGITUD_MAXIMA + " caracteres");
        }
        return limpio;
    }

    private static <T> T requerir(T valor, String mensaje) {
        if (valor == null) {
            throw new ProductoInvalidoException(mensaje);
        }
        return valor;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoProducto getTipo() {
        return tipo;
    }

    public TasaInteres getTasa() {
        return tasa;
    }

    public EstadoProducto getEstado() {
        return estado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Producto otro)) {
            return false;
        }
        return id.equals(otro.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Producto{id=%s, nombre='%s', tipo=%s, estado=%s}".formatted(id, nombre, tipo, estado);
    }
}
