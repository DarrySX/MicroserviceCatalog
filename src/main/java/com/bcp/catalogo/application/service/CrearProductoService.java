package com.bcp.catalogo.application.service;

import com.bcp.catalogo.application.port.in.CrearProductoCommand;
import com.bcp.catalogo.application.port.in.CrearProductoUseCase;
import com.bcp.catalogo.application.port.out.ProductoRepositoryPort;
import com.bcp.catalogo.domain.model.Producto;
import com.bcp.catalogo.domain.model.TasaInteres;

/**
 * Caso de uso de alta de producto. Traduce el comando de entrada en un producto
 * de dominio (que valida sus propias invariantes) y lo persiste vía el puerto.
 * No contiene reglas de negocio: esas viven en el dominio.
 */
public class CrearProductoService implements CrearProductoUseCase {

    private final ProductoRepositoryPort productoRepository;

    public CrearProductoService(ProductoRepositoryPort productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    public Producto crear(CrearProductoCommand comando) {
        Producto producto = Producto.crear(
                comando.nombre(),
                comando.tipo(),
                TasaInteres.de(comando.tasaInteres()));
        return productoRepository.guardar(producto);
    }
}
