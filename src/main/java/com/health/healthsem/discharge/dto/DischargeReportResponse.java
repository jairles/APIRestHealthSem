package com.health.healthsem.discharge.dto;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Representacion completa de un informe de alta. Se devuelve en las consultas
 * por identificador y en las operaciones de alta y actualizacion.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DischargeReportResponse(
        UUID id,
        DocumentDataResponse document,
        IssuingInstitutionResponse issuingInstitution,
        PatientDataResponse patient,
        CareProcessResponse careProcess,
        Instant createdAt,
        Instant updatedAt
) {
}
