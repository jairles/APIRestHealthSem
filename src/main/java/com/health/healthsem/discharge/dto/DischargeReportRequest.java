package com.health.healthsem.discharge.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

/**
 * Cuerpo de entrada para crear y actualizar informes de alta hospitalaria.
 * Las validaciones se aplican antes de entrar al servicio y se traducen
 * automaticamente a 400 con ProblemDetail.
 */
public record DischargeReportRequest(

        @NotNull(message = "los datos del documento son obligatorios")
        @Valid
        DocumentDataRequest document,

        @NotNull(message = "los datos de la institucion emisora son obligatorios")
        @Valid
        IssuingInstitutionRequest issuingInstitution,

        @NotNull(message = "los datos del paciente son obligatorios")
        @Valid
        PatientDataRequest patient,

        @NotNull(message = "los datos del proceso asistencial son obligatorios")
        @Valid
        CareProcessRequest careProcess
) {

    /**
     * Regla cruzada: la fecha de nacimiento no puede ser posterior a la fecha
     * del informe. Si falta alguno de los dos valores, la validacion de
     * obligatoriedad ya se encarga de rechazarlo.
     */
    @AssertTrue(message = "la fecha de nacimiento no puede ser posterior a la fecha del informe")
    @JsonIgnore
    public boolean isBirthDateConsistent() {
        if (document == null || patient == null
                || document.reportDateTime() == null || patient.birthDate() == null) {
            return true;
        }
        return !patient.birthDate().isAfter(document.reportDateTime().toLocalDate());
    }
}
