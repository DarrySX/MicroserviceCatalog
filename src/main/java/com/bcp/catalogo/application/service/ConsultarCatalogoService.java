package com.bcp.catalogo.application.service;

import com.bcp.catalogo.application.port.in.ConsultarCatalogoUseCase;
import com.bcp.catalogo.application.port.out.ProductoRepositoryPort;
import com.bcp.catalogo.domain.exception.ProductoNoEncontradoException;
import com.bcp.catalogo.domain.model.Producto;
import java.util.List;
import java.util.UUID;

/**
 * Caso de uso de consulta del catálogo. Delega la lectura al puerto de salida y
 * traduce la ausencia de un producto en una excepción de negocio explícita.
 */
public class ConsultarCatalogoService implements ConsultarCatalogoUseCase {

    private final ProductoRepositoryPort productoRepository;

    public ConsultarCatalogoService(ProductoRepositoryPort productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    public List<Producto> listar() {
        return productoRepository.listarTodos();
    }

    @Override
    public Producto buscarPorId(UUID id) {
        return productoRepository.buscarPorId(id)
                .orElseThrow(() -> new ProductoNoEncontradoException(id));
    }
}
