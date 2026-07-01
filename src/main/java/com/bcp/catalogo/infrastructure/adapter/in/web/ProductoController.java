package com.bcp.catalogo.infrastructure.adapter.in.web;

import com.bcp.catalogo.application.port.in.CambiarEstadoProductoUseCase;
import com.bcp.catalogo.application.port.in.ConsultarCatalogoUseCase;
import com.bcp.catalogo.application.port.in.CrearProductoCommand;
import com.bcp.catalogo.application.port.in.CrearProductoUseCase;
import com.bcp.catalogo.domain.model.Producto;
import com.bcp.catalogo.infrastructure.adapter.in.web.dto.CrearProductoRequest;
import com.bcp.catalogo.infrastructure.adapter.in.web.dto.ProductoResponse;
import com.bcp.catalogo.infrastructure.observability.CatalogoMetrics;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adaptador de entrada REST del catálogo. Traduce HTTP↔casos de uso: recibe DTOs,
 * los convierte en comandos, invoca los puertos de entrada y devuelve DTOs. No
 * contiene lógica de negocio ni conoce la persistencia.
 */
@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Alta, consulta y activación/desactivación de productos del catálogo")
public class ProductoController {

    private final CrearProductoUseCase crearProducto;
    private final ConsultarCatalogoUseCase consultarCatalogo;
    private final CambiarEstadoProductoUseCase cambiarEstado;
    private final CatalogoMetrics metrics;

    public ProductoController(CrearProductoUseCase crearProducto,
                              ConsultarCatalogoUseCase consultarCatalogo,
                              CambiarEstadoProductoUseCase cambiarEstado,
                              CatalogoMetrics metrics) {
        this.crearProducto = crearProducto;
        this.consultarCatalogo = consultarCatalogo;
        this.cambiarEstado = cambiarEstado;
        this.metrics = metrics;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear un producto", description = "Da de alta un producto. Requiere rol ADMIN.")
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody CrearProductoRequest request) {
        Producto creado = crearProducto.crear(
                new CrearProductoCommand(request.nombre(), request.tipo(), request.tasaInteres()));
        metrics.productoCreado("rest", creado.getTipo());
        URI ubicacion = URI.create("/api/v1/productos/" + creado.getId());
        return ResponseEntity.created(ubicacion).body(ProductoResponse.desde(creado));
    }

    @GetMapping
    @Operation(summary = "Listar productos", description = "Devuelve todos los productos del catálogo.")
    public List<ProductoResponse> listar() {
        return consultarCatalogo.listar().stream()
                .map(ProductoResponse::desde)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar producto por id")
    public ProductoResponse buscarPorId(@PathVariable UUID id) {
        return ProductoResponse.desde(consultarCatalogo.buscarPorId(id));
    }

    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activar un producto", description = "Requiere rol ADMIN.")
    public ProductoResponse activar(@PathVariable UUID id) {
        return ProductoResponse.desde(cambiarEstado.activar(id));
    }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desactivar un producto", description = "Requiere rol ADMIN.")
    public ProductoResponse desactivar(@PathVariable UUID id) {
        return ProductoResponse.desde(cambiarEstado.desactivar(id));
    }
}
