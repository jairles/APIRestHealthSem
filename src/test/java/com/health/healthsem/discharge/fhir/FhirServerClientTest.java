package com.health.healthsem.discharge.fhir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import java.io.IOException;
import java.time.Duration;
import java.util.UUID;

import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.Patient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class FhirServerClientTest {

    private static final String SERVER_URL = "http://localhost:8081/fhir";
    private static final MediaType FHIR_JSON = MediaType.parseMediaType("application/fhir+json");
    private static final FhirServerProperties PROPERTIES =
            new FhirServerProperties(SERVER_URL, Duration.ofSeconds(5), Duration.ofSeconds(30));

    private MockRestServiceServer server;
    private FhirServerClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new FhirServerClient(builder.build(), PROPERTIES);
    }

    @Test
    void sendsTransactionBundleAsFhirJson() {
        server.expect(requestTo(SERVER_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.CONTENT_TYPE, "application/fhir+json"))
                .andExpect(header(HttpHeaders.ACCEPT, "application/fhir+json"))
                .andExpect(content().string(containsString("\"type\":\"transaction\"")))
                .andExpect(content().string(containsString("\"request\"")))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(FHIR_JSON)
                        .body("""
                                {"resourceType":"Bundle","type":"transaction-response"}
                                """));

        client.send(transactionBundle());

        server.verify();
    }

    @Test
    void throwsServerExceptionWithOperationOutcomeIssues() {
        server.expect(requestTo(SERVER_URL))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(FHIR_JSON)
                        .body("""
                                {"resourceType":"OperationOutcome","issue":[
                                  {"severity":"error","diagnostics":"El paciente no es valido"}
                                ]}
                                """));

        assertThatThrownBy(() -> client.send(transactionBundle()))
                .isInstanceOfSatisfying(FhirServerException.class, ex -> {
                    assertThat(ex.getFhirStatus()).isEqualTo(400);
                    assertThat(ex.getIssues()).containsExactly("El paciente no es valido");
                    assertThat(ex.isUnavailable()).isFalse();
                });
    }

    @Test
    void marksConnectionFailuresAsUnavailable() {
        server.expect(requestTo(SERVER_URL))
                .andRespond(withException(new IOException("Connection refused")));

        assertThatThrownBy(() -> client.send(transactionBundle()))
                .isInstanceOfSatisfying(FhirServerException.class, ex -> {
                    assertThat(ex.isUnavailable()).isTrue();
                    assertThat(ex.getFhirStatus()).isNull();
                    assertThat(ex.getIssues()).isEmpty();
                });
    }

    private static Bundle transactionBundle() {
        Bundle bundle = new Bundle();
        bundle.setType(Bundle.BundleType.TRANSACTION);
        bundle.addEntry()
                .setFullUrl("urn:uuid:" + UUID.randomUUID())
                .setResource(new Patient().setId("patient-1"))
                .getRequest().setMethod(Bundle.HTTPVerb.POST).setUrl("Patient");
        return bundle;
    }
}
