package com.health.healthsem.discharge.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Proceso asistencial en la respuesta. Las listas siempre viajan informadas,
 * aunque sea como array vacio.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CareProcessResponse(
        String dischargeReason,
        String admissionReason,
        String admissionType,
        String physicalExaminationSummary,
        String laboratoryResultsSummary,
        String imagingResultsSummary,
        String otherTestsSummary,
        String clinicalEvolution,
        String primaryDiagnosisDescription,
        String primaryDiagnosisCode,
        List<ProcedureResponse> procedures,
        String dischargeTreatment,
        String generalRecommendations,
        List<String> dischargeMedications,
        List<AllergyResponse> allergies,
        String followUpRecommendations
) {
}
