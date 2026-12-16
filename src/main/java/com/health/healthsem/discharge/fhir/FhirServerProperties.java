package com.health.healthsem.discharge.fhir;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Configuracion de la conexion con el servidor FHIR.
 *
 * @param serverUrl      URL base del servidor FHIR
 * @param connectTimeout tiempo maximo para establecer la conexion
 * @param readTimeout    tiempo maximo de espera de la respuesta
 */
@ConfigurationProperties(prefix = "app.fhir")
public record FhirServerProperties(
        @DefaultValue("http://localhost:8081/fhir") String serverUrl,
        @DefaultValue("5s") Duration connectTimeout,
        @DefaultValue("30s") Duration readTimeout
) {
}
