package com.bcp.catalogo.application.service;

import com.bcp.catalogo.application.port.in.IngestaProductoCommand;
import com.bcp.catalogo.application.port.in.IngestarProductoUseCase;
import com.bcp.catalogo.application.port.out.ProductoRepositoryPort;
import com.bcp.catalogo.application.port.out.RegistroEventosPort;
import com.bcp.catalogo.domain.model.Producto;
import com.bcp.catalogo.domain.model.TasaInteres;
import java.util.Optional;

/**
 * Caso de uso de ingesta idempotente. Si la clave del evento ya fue registrada,
 * ignora el mensaje (duplicado); en caso contrario crea el producto de dominio,
 * lo persiste y registra la clave.
 *
 * <p>La atomicidad del conjunto (comprobar → guardar → registrar) la garantiza la
 * frontera transaccional del adaptador de entrada, apoyada en la unicidad de la
 * clave de evento: ante una carrera, el segundo registro falla y revierte todo.</p>
 */
public class IngestarProductoService implements IngestarProductoUseCase {

    private final ProductoRepositoryPort productoRepository;
    private final RegistroEventosPort registroEventos;

    public IngestarProductoService(ProductoRepositoryPort productoRepository,
                                   RegistroEventosPort registroEventos) {
        this.productoRepository = productoRepository;
        this.registroEventos = registroEventos;
    }

    @Override
    public Optional<Producto> ingestar(IngestaProductoCommand comando) {
        if (registroEventos.yaProcesado(comando.claveIdempotencia())) {
            return Optional.empty();
        }
        Producto producto = Producto.crear(
                comando.nombre(),
                comando.tipo(),
                TasaInteres.de(comando.tasaInteres()));
        Producto guardado = productoRepository.guardar(producto);
        registroEventos.registrar(comando.claveIdempotencia());
        return Optional.of(guardado);
    }
}
