package com.health.healthsem.discharge;

import java.time.Instant;
import java.util.UUID;

/**
 * Modelo de dominio inmutable de un informe de alta hospitalaria.
 * No se expone directamente en el API: los controladores trabajan con los
 * DTO de {@code discharge.dto}.
 */
public record DischargeReport(
        UUID id,
        DocumentData document,
        IssuingInstitution issuingInstitution,
        PatientData patient,
        CareProcess careProcess,
        Instant createdAt,
        Instant updatedAt
) {

    public static DischargeReport create(
            DocumentData document,
            IssuingInstitution issuingInstitution,
            PatientData patient,
            CareProcess careProcess
    ) {
        Instant now = Instant.now();
        return new DischargeReport(
                UUID.randomUUID(),
                document,
                issuingInstitution,
                patient,
                careProcess,
                now,
                now
        );
    }

    public DischargeReport withContent(
            DocumentData document,
            IssuingInstitution issuingInstitution,
            PatientData patient,
            CareProcess careProcess
    ) {
        return new DischargeReport(id, document, issuingInstitution, patient, careProcess, createdAt, Instant.now());
    }
}
