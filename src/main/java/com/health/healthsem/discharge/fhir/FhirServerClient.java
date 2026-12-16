package com.health.healthsem.discharge.fhir;

import java.util.ArrayList;
import java.util.List;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.parser.DataFormatException;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.OperationOutcome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * Envia el Bundle del informe al servidor FHIR y registra su respuesta.
 *
 * <p>El Bundle ya se construye como {@code transaction} en
 * {@link FhirBundleMapper}; aqui solo se serializa y se hace la peticion HTTP.
 */
@Component
@Profile("fhir")
public class FhirServerClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(FhirServerClient.class);
    private static final MediaType FHIR_JSON = MediaType.parseMediaType("application/fhir+json");
    private static final FhirContext FHIR_CONTEXT = FhirContext.forR5();

    private final RestClient restClient;
    private final FhirServerProperties properties;

    public FhirServerClient(RestClient restClient, FhirServerProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    /**
     * Envia el Bundle al servidor FHIR. Cualquier respuesta 2xx se considera
     * correcta; un error HTTP o de conexion se traduce a
     * {@link FhirServerException}.
     */
    public void send(Bundle bundle) {
        String payload = FHIR_CONTEXT.newJsonParser().encodeResourceToString(bundle);

        try {
            ResponseEntity<String> response = restClient.post()
                    .uri(properties.serverUrl())
                    .contentType(FHIR_JSON)
                    .accept(FHIR_JSON)
                    .body(payload)
                    .retrieve()
                    .toEntity(String.class);

            logResponse(response.getStatusCode().value(), response.getBody());
        } catch (RestClientResponseException ex) {
            int status = ex.getStatusCode().value();
            String body = ex.getResponseBodyAsString();
            LOGGER.error("El servidor FHIR rechazo el Bundle: status={}, respuesta={}", status, body);
            throw FhirServerException.rejected(status, extractIssues(body));
        } catch (ResourceAccessException ex) {
            LOGGER.error("No se pudo conectar con el servidor FHIR en {}: {}",
                    properties.serverUrl(), ex.getMessage());
            throw FhirServerException.unavailable(properties.serverUrl(), ex);
        }
    }

    private void logResponse(int status, String body) {
        String response = (body == null || body.isBlank()) ? "(sin cuerpo)" : body;
        LOGGER.info("Respuesta del servidor FHIR: status={}, respuesta={}", status, response);
    }

    /** Extrae los diagnosticos de un OperationOutcome, si el cuerpo lo es. */
    private List<String> extractIssues(String body) {
        if (body == null || body.isBlank()) {
            return List.of();
        }
        try {
            var resource = FHIR_CONTEXT.newJsonParser().parseResource(body);
            if (resource instanceof OperationOutcome outcome) {
                List<String> issues = new ArrayList<>();
                for (OperationOutcome.OperationOutcomeIssueComponent issue : outcome.getIssue()) {
                    String text = issue.getDiagnostics();
                    if ((text == null || text.isBlank()) && issue.getDetails() != null) {
                        text = issue.getDetails().getText();
                    }
                    if (text != null && !text.isBlank()) {
                        issues.add(text);
                    }
                }
                return issues;
            }
        } catch (DataFormatException | IllegalArgumentException ex) {
            LOGGER.debug("La respuesta de error del servidor FHIR no es un OperationOutcome JSON", ex);
        }
        return List.of();
    }
}
