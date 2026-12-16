package com.health.healthsem.discharge;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Prueba de extremo a extremo del API de informes de alta: arranca el contexto
 * completo y recorre el ciclo de vida del recurso por HTTP con datos
 * sinteticos.
 */
@SpringBootTest
@AutoConfigureMockMvc
class DischargeReportApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsRetrievesUpdatesAndDeletesAReport() throws Exception {
        String location = mockMvc.perform(post("/api/v1/discharge-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fixture("discharge-report-valid.json")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/discharge-reports/")))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.document.reportType").value("INFORME_ALTA"))
                // Jackson normaliza los OffsetDateTime de salida a UTC (mismo instante).
                .andExpect(jsonPath("$.document.reportDateTime").value("2024-06-12T08:30:00Z"))
                .andExpect(jsonPath("$.document.responsibleService").value("Cardiologia"))
                .andExpect(jsonPath("$.issuingInstitution.ciasCode").value("CIAS-28001"))
                .andExpect(jsonPath("$.patient.firstName").value("Ana"))
                .andExpect(jsonPath("$.patient.sexCode").value("F"))
                .andExpect(jsonPath("$.patient.documentNumber").value("00000000T"))
                .andExpect(jsonPath("$.careProcess.primaryDiagnosisDescription").value("Angina estable"))
                .andExpect(jsonPath("$.careProcess.procedures.length()").value(2))
                .andExpect(jsonPath("$.careProcess.dischargeMedications.length()").value(2))
                .andExpect(jsonPath("$.careProcess.allergies.length()").value(2))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty())
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patient.firstSurname").value("Garcia"))
                .andExpect(jsonPath("$.careProcess.procedures[0].code").value("PROC-001"));

        mockMvc.perform(put(location)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fixture("discharge-report-minimal.json")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.document.responsibleService").value("Medicina Interna"))
                .andExpect(jsonPath("$.careProcess.procedures").isArray())
                .andExpect(jsonPath("$.careProcess.procedures.length()").value(0))
                .andExpect(jsonPath("$.careProcess.allergies.length()").value(0))
                .andExpect(jsonPath("$.careProcess.dischargeMedications.length()").value(0));

        mockMvc.perform(delete(location))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(location))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Recurso no encontrado"));
    }

    @Test
    void rejectsMissingRequiredFieldsWithProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/discharge-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fixture("discharge-report-missing-required.json")))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validacion fallida"))
                .andExpect(jsonPath("$.errors.length()").value(greaterThanOrEqualTo(3)));
    }

    @Test
    void rejectsProcedureWithoutDescriptionOrCode() throws Exception {
        mockMvc.perform(post("/api/v1/discharge-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fixture("discharge-report-empty-procedure.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validacion fallida"))
                .andExpect(jsonPath("$.errors[*].message",
                        hasItem(containsString("descripcion o codigo"))));
    }

    @Test
    void rejectsEmptyAddressWhenItIsInformed() throws Exception {
        mockMvc.perform(post("/api/v1/discharge-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fixture("discharge-report-empty-address.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validacion fallida"))
                .andExpect(jsonPath("$.errors[*].message",
                        hasItem(containsString("al menos un campo"))));
    }

    @Test
    void rejectsBirthDateAfterReportDate() throws Exception {
        mockMvc.perform(post("/api/v1/discharge-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fixture("discharge-report-birth-after-report.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validacion fallida"))
                .andExpect(jsonPath("$.errors[*].message",
                        hasItem(containsString("no puede ser posterior a la fecha del informe"))));
    }

    @Test
    void rejectsInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/v1/discharge-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fixture("discharge-report-invalid-email.json")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validacion fallida"))
                .andExpect(jsonPath("$.errors[*].message",
                        hasItem(containsString("correo del paciente"))));
    }

    @Test
    void rejectsUnknownSexCodeAtDeserialization() throws Exception {
        mockMvc.perform(post("/api/v1/discharge-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fixture("discharge-report-invalid-sex.json")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsPagedSummaryList() throws Exception {
        mockMvc.perform(post("/api/v1/discharge-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fixture("discharge-report-valid.json")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/discharge-reports")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.content[0].id").isNotEmpty())
                .andExpect(jsonPath("$.content[0].reportType").value("INFORME_ALTA"))
                .andExpect(jsonPath("$.content[0].reportDateTime").isNotEmpty())
                .andExpect(jsonPath("$.content[0].patientFullName").value("Ana Garcia Lopez"))
                .andExpect(jsonPath("$.content[0].responsibleService").value("Cardiologia"))
                .andExpect(jsonPath("$.content[0].careProcess").doesNotExist())
                .andExpect(jsonPath("$.content[0].patient").doesNotExist());
    }

    @Test
    void rejectsInvalidPaginationParameters() throws Exception {
        mockMvc.perform(get("/api/v1/discharge-reports").param("size", "500"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validacion fallida"));
    }

    @Test
    void returns404ForUnknownReport() throws Exception {
        mockMvc.perform(get("/api/v1/discharge-reports/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso no encontrado"));
    }

    @Test
    void publishesOpenApiContractAndHealthCheck() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("HealthSem API"))
                .andExpect(jsonPath("$.paths['/api/v1/discharge-reports']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/discharge-reports/{id}']").exists());

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    private String fixture(String name) throws Exception {
        return new ClassPathResource("fixtures/" + name).getContentAsString(StandardCharsets.UTF_8);
    }
}
