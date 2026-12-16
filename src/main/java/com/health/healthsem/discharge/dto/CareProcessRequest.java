package com.health.healthsem.discharge.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Informacion clinica del proceso asistencial. Las listas son opcionales y
 * cada elemento se valida de forma independiente.
 */
public record CareProcessRequest(

        @NotBlank(message = "el motivo del alta es obligatorio")
        @Size(max = 2000, message = "el motivo del alta no puede superar 2000 caracteres")
        String dischargeReason,

        @NotBlank(message = "el motivo del ingreso es obligatorio")
        @Size(max = 2000, message = "el motivo del ingreso no puede superar 2000 caracteres")
        String admissionReason,

        @NotBlank(message = "el tipo de ingreso es obligatorio")
        @Size(max = 40, message = "el tipo de ingreso no puede superar 40 caracteres")
        String admissionType,

        @Size(max = 8000, message = "el resumen de exploracion fisica no puede superar 8000 caracteres")
        String physicalExaminationSummary,

        @Size(max = 8000, message = "el resumen de laboratorio no puede superar 8000 caracteres")
        String laboratoryResultsSummary,

        @Size(max = 8000, message = "el resumen de pruebas de imagen no puede superar 8000 caracteres")
        String imagingResultsSummary,

        @Size(max = 8000, message = "el resumen de otras pruebas no puede superar 8000 caracteres")
        String otherTestsSummary,

        @Size(max = 8000, message = "la evolucion clinica no puede superar 8000 caracteres")
        String clinicalEvolution,

        @NotBlank(message = "la descripcion del diagnostico principal es obligatoria")
        @Size(max = 2000, message = "el diagnostico principal no puede superar 2000 caracteres")
        String primaryDiagnosisDescription,

        @Size(max = 40, message = "el codigo del diagnostico no puede superar 40 caracteres")
        String primaryDiagnosisCode,

        @Size(max = 100, message = "no se pueden informar mas de 100 procedimientos")
        List<@NotNull(message = "el procedimiento no puede ser nulo")
             @Valid ProcedureRequest> procedures,

        @Size(max = 4000, message = "el tratamiento al alta no puede superar 4000 caracteres")
        String dischargeTreatment,

        @Size(max = 4000, message = "las recomendaciones generales no pueden superar 4000 caracteres")
        String generalRecommendations,

        @Size(max = 100, message = "no se pueden informar mas de 100 medicamentos")
        List<@NotBlank(message = "el medicamento no puede estar vacio")
             @Size(max = 500, message = "el medicamento no puede superar 500 caracteres") String> dischargeMedications,

        @Size(max = 100, message = "no se pueden informar mas de 100 alergias")
        List<@NotNull(message = "la alergia no puede ser nula")
             @Valid AllergyRequest> allergies,

        @Size(max = 4000, message = "las recomendaciones de seguimiento no pueden superar 4000 caracteres")
        String followUpRecommendations
) {
}
