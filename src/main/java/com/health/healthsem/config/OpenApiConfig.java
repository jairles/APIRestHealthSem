package com.health.healthsem.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

/**
 * Metadatos del contrato OpenAPI que se publica en /v3/api-docs.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI healthSemOpenApi(@Value("${app.api.version:1.0.0}") String apiVersion) {
        return new OpenAPI().info(new Info()
                .title("HealthSem API")
                .version(apiVersion)
                .description("""
                        API REST para el intercambio de informes de alta hospitalaria.

                        Recurso principal: /api/v1/discharge-reports. El listado devuelve
                        un resumen y el detalle completo se consulta por identificador.
                        Convenciones: versionado en la ruta (/api/v1), errores en formato
                        RFC 9457 (application/problem+json) y paginacion por query params.
                        """)
                .contact(new Contact().name("TFG HealthSem")));
    }
}
