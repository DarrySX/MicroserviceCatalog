package com.bcp.catalogo.infrastructure.config;

import com.bcp.catalogo.application.port.in.CambiarEstadoProductoUseCase;
import com.bcp.catalogo.application.port.in.ConsultarCatalogoUseCase;
import com.bcp.catalogo.application.port.in.ConsultarTasaReferenciaUseCase;
import com.bcp.catalogo.application.port.in.CrearProductoUseCase;
import com.bcp.catalogo.application.port.in.IngestarProductoUseCase;
import com.bcp.catalogo.application.port.out.ProductoRepositoryPort;
import com.bcp.catalogo.application.port.out.RegistroEventosPort;
import com.bcp.catalogo.application.port.out.TasaReferenciaPort;
import com.bcp.catalogo.application.service.CambiarEstadoProductoService;
import com.bcp.catalogo.application.service.ConsultarCatalogoService;
import com.bcp.catalogo.application.service.ConsultarTasaReferenciaService;
import com.bcp.catalogo.application.service.CrearProductoService;
import com.bcp.catalogo.application.service.IngestarProductoService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cableado (wiring) de los casos de uso. Mantiene la capa de aplicación libre de
 * anotaciones de Spring: aquí, en infraestructura, es donde el framework construye
 * los servicios inyectándoles el puerto de salida (DIP). Para agregar un caso de
 * uso basta declarar otro {@code @Bean}.
 */
@Configuration
public class UseCaseConfiguration {

    @Bean
    CrearProductoUseCase crearProductoUseCase(ProductoRepositoryPort productoRepository) {
        return new CrearProductoService(productoRepository);
    }

    @Bean
    ConsultarCatalogoUseCase consultarCatalogoUseCase(ProductoRepositoryPort productoRepository) {
        return new ConsultarCatalogoService(productoRepository);
    }

    @Bean
    CambiarEstadoProductoUseCase cambiarEstadoProductoUseCase(ProductoRepositoryPort productoRepository) {
        return new CambiarEstadoProductoService(productoRepository);
    }

    @Bean
    IngestarProductoUseCase ingestarProductoUseCase(ProductoRepositoryPort productoRepository,
                                                    RegistroEventosPort registroEventos) {
        return new IngestarProductoService(productoRepository, registroEventos);
    }

    @Bean
    ConsultarTasaReferenciaUseCase consultarTasaReferenciaUseCase(TasaReferenciaPort tasaReferencia) {
        return new ConsultarTasaReferenciaService(tasaReferencia);
    }
}
