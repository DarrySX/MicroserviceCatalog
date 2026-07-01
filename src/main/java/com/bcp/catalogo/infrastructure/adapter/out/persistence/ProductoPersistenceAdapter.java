package com.bcp.catalogo.infrastructure.adapter.out.persistence;

import com.bcp.catalogo.application.port.out.ProductoRepositoryPort;
import com.bcp.catalogo.domain.model.Producto;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Adaptador de salida que satisface {@link ProductoRepositoryPort} con PostgreSQL
 * (vía Spring Data JPA). Traduce dominio↔entidad y define la frontera transaccional:
 * las transacciones son un concern de infraestructura, no de la aplicación pura.
 */
@Component
public class ProductoPersistenceAdapter implements ProductoRepositoryPort {

    private final ProductoJpaRepository jpaRepository;

    public ProductoPersistenceAdapter(ProductoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @Transactional
    public Producto guardar(Producto producto) {
        ProductoEntity guardada = jpaRepository.save(ProductoPersistenceMapper.aEntidad(producto));
        return ProductoPersistenceMapper.aDominio(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Producto> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(ProductoPersistenceMapper::aDominio);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> listarTodos() {
        return jpaRepository.findAll().stream()
                .map(ProductoPersistenceMapper::aDominio)
                .toList();
    }
}
