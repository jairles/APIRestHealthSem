package com.health.healthsem.discharge.fhir;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.hl7.fhir.r5.model.Bundle;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Prueba la respuesta del API cuando el repositorio FHIR delega el envio en
 * {@link FhirServerClient}. El cliente se sustituye para no necesitar un
 * servidor FHIR real.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("fhir")
class FhirServerApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FhirServerClient fhirServerClient;

    @Test
    void returnsCreatedWhenFhirServerAcceptsTheBundle() throws Exception {
        mockMvc.perform(post("/api/v1/discharge-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fixture("discharge-report-valid.json")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty());

        verify(fhirServerClient).send(any(Bundle.class));
    }

    @Test
    void returnsBadGatewayWhenFhirServerRejectsTheBundle() throws Exception {
        doThrow(FhirServerException.rejected(400, List.of("El paciente no es valido")))
                .when(fhirServerClient).send(any(Bundle.class));

        mockMvc.perform(post("/api/v1/discharge-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fixture("discharge-report-valid.json")))
                .andExpect(status().isBadGateway())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("El servidor FHIR rechazo el informe"))
                .andExpect(jsonPath("$.fhirStatus").value(400))
                .andExpect(jsonPath("$.errors[0]").value("El paciente no es valido"));
    }

    @Test
    void returnsServiceUnavailableWhenFhirServerIsDown() throws Exception {
        doThrow(FhirServerException.unavailable(
                        "http://localhost:8081/fhir", new IOException("Connection refused")))
                .when(fhirServerClient).send(any(Bundle.class));

        mockMvc.perform(post("/api/v1/discharge-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fixture("discharge-report-valid.json")))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Servidor FHIR no disponible"));
    }

    private String fixture(String name) throws Exception {
        return new ClassPathResource("fixtures/" + name)
                .getContentAsString(StandardCharsets.UTF_8);
    }
}
