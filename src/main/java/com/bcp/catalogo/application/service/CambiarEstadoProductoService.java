package com.bcp.catalogo.application.service;

import com.bcp.catalogo.application.port.in.CambiarEstadoProductoUseCase;
import com.bcp.catalogo.application.port.out.ProductoRepositoryPort;
import com.bcp.catalogo.domain.exception.ProductoNoEncontradoException;
import com.bcp.catalogo.domain.model.Producto;
import java.util.UUID;

/**
 * Caso de uso de activación/desactivación de un producto. Recupera el agregado,
 * delega la transición de estado al dominio (que valida su validez) y persiste
 * el resultado.
 */
public class CambiarEstadoProductoService implements CambiarEstadoProductoUseCase {

    private final ProductoRepositoryPort productoRepository;

    public CambiarEstadoProductoService(ProductoRepositoryPort productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    public Producto activar(UUID id) {
        Producto producto = obtener(id);
        producto.activar();
        return productoRepository.guardar(producto);
    }

    @Override
    public Producto desactivar(UUID id) {
        Producto producto = obtener(id);
        producto.desactivar();
        return productoRepository.guardar(producto);
    }

    private Producto obtener(UUID id) {
        return productoRepository.buscarPorId(id)
                .orElseThrow(() -> new ProductoNoEncontradoException(id));
    }
}
