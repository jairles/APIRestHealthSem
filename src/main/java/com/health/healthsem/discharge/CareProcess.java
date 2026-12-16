package com.health.healthsem.discharge;

import java.util.List;

/**
 * Informacion clinica del proceso asistencial. Las listas nunca son nulas:
 * si el cliente no las envia, se normalizan a lista vacia.
 */
public record CareProcess(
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
        List<Procedure> procedures,
        String dischargeTreatment,
        String generalRecommendations,
        List<String> dischargeMedications,
        List<Allergy> allergies,
        String followUpRecommendations
) {

    public CareProcess {
        procedures = procedures == null ? List.of() : List.copyOf(procedures);
        dischargeMedications = dischargeMedications == null ? List.of() : List.copyOf(dischargeMedications);
        allergies = allergies == null ? List.of() : List.copyOf(allergies);
    }
}
