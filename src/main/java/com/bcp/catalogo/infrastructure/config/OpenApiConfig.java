package com.bcp.catalogo.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Documentación OpenAPI del catálogo. Declara el esquema de seguridad JWT (Bearer)
 * de forma global, de modo que Swagger UI muestre el botón "Authorize" y envíe el
 * token en cada petición a los endpoints protegidos.
 */
@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_JWT = "bearer-jwt";

    @Bean
    public OpenAPI catalogoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Catálogo de Productos Financieros")
                        .description("Microservicio de catálogo (cuentas, tarjetas, préstamos, seguros) "
                                + "con arquitectura hexagonal, ingesta asíncrona por Kafka y seguridad JWT.")
                        .version("v1")
                        .contact(new Contact().name("Equipo Catálogo - BCP"))
                        .license(new License().name("Uso interno")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT,
                        new SecurityScheme()
                                .name(ESQUEMA_JWT)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
