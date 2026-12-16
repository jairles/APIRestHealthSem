package com.health.healthsem.discharge;

import java.util.List;
import java.util.stream.Stream;

import com.health.healthsem.discharge.dto.AddressRequest;
import com.health.healthsem.discharge.dto.AddressResponse;
import com.health.healthsem.discharge.dto.AllergyRequest;
import com.health.healthsem.discharge.dto.AllergyResponse;
import com.health.healthsem.discharge.dto.CareProcessRequest;
import com.health.healthsem.discharge.dto.CareProcessResponse;
import com.health.healthsem.discharge.dto.DischargeReportRequest;
import com.health.healthsem.discharge.dto.DischargeReportResponse;
import com.health.healthsem.discharge.dto.DischargeReportSummaryResponse;
import com.health.healthsem.discharge.dto.DocumentDataRequest;
import com.health.healthsem.discharge.dto.DocumentDataResponse;
import com.health.healthsem.discharge.dto.IssuingInstitutionRequest;
import com.health.healthsem.discharge.dto.IssuingInstitutionResponse;
import com.health.healthsem.discharge.dto.PatientDataRequest;
import com.health.healthsem.discharge.dto.PatientDataResponse;
import com.health.healthsem.discharge.dto.ProcedureRequest;
import com.health.healthsem.discharge.dto.ProcedureResponse;

/**
 * Convierte entre el modelo de dominio y los DTO del API. Es una clase
 * utilitaria sin estado: no necesita ser un bean de Spring.
 */
public final class DischargeReportMapper {

    private DischargeReportMapper() {
    }

    public static DischargeReport toDomain(DischargeReportRequest request) {
        return DischargeReport.create(
                toDomain(request.document()),
                toDomain(request.issuingInstitution()),
                toDomain(request.patient()),
                toDomain(request.careProcess())
        );
    }

    public static DischargeReportResponse toResponse(DischargeReport report) {
        return new DischargeReportResponse(
                report.id(),
                toResponse(report.document()),
                toResponse(report.issuingInstitution()),
                toResponse(report.patient()),
                toResponse(report.careProcess()),
                report.createdAt(),
                report.updatedAt()
        );
    }

    public static DischargeReportSummaryResponse toSummary(DischargeReport report) {
        return new DischargeReportSummaryResponse(
                report.id(),
                report.document().reportType(),
                report.document().reportDateTime(),
                fullName(report.patient()),
                report.document().responsibleService(),
                report.createdAt(),
                report.updatedAt()
        );
    }

    private static DocumentData toDomain(DocumentDataRequest request) {
        return new DocumentData(
                request.reportType(),
                request.reportDateTime(),
                request.responsibleProfessionalId(),
                request.responsibleProfessionalName(),
                request.responsibleService()
        );
    }

    private static IssuingInstitution toDomain(IssuingInstitutionRequest request) {
        return new IssuingInstitution(
                request.ciasCode(),
                request.centerName(),
                toDomain(request.address()),
                request.phone(),
                request.email()
        );
    }

    private static PatientData toDomain(PatientDataRequest request) {
        return new PatientData(
                request.firstName(),
                request.firstSurname(),
                request.secondSurname(),
                request.birthDate(),
                request.sexCode(),
                request.documentType(),
                request.documentNumber(),
                request.autonomicId(),
                toDomain(request.address()),
                request.phone(),
                request.email()
        );
    }

    private static CareProcess toDomain(CareProcessRequest request) {
        return new CareProcess(
                request.dischargeReason(),
                request.admissionReason(),
                request.admissionType(),
                request.physicalExaminationSummary(),
                request.laboratoryResultsSummary(),
                request.imagingResultsSummary(),
                request.otherTestsSummary(),
                request.clinicalEvolution(),
                request.primaryDiagnosisDescription(),
                request.primaryDiagnosisCode(),
                toProcedures(request.procedures()),
                request.dischargeTreatment(),
                request.generalRecommendations(),
                request.dischargeMedications(),
                toAllergies(request.allergies()),
                request.followUpRecommendations()
        );
    }

    private static Address toDomain(AddressRequest request) {
        if (request == null) {
            return null;
        }
        return new Address(
                request.roadType(),
                request.roadName(),
                request.buildingNumber(),
                request.postalCode(),
                request.municipality(),
                request.province(),
                request.country()
        );
    }

    private static List<Procedure> toProcedures(List<ProcedureRequest> requests) {
        if (requests == null) {
            return List.of();
        }
        return requests.stream()
                .map(procedure -> new Procedure(procedure.description(), procedure.code()))
                .toList();
    }

    private static List<Allergy> toAllergies(List<AllergyRequest> requests) {
        if (requests == null) {
            return List.of();
        }
        return requests.stream()
                .map(allergy -> new Allergy(allergy.description(), allergy.code()))
                .toList();
    }

    private static DocumentDataResponse toResponse(DocumentData document) {
        return new DocumentDataResponse(
                document.reportType(),
                document.reportDateTime(),
                document.responsibleProfessionalId(),
                document.responsibleProfessionalName(),
                document.responsibleService()
        );
    }

    private static IssuingInstitutionResponse toResponse(IssuingInstitution institution) {
        return new IssuingInstitutionResponse(
                institution.ciasCode(),
                institution.centerName(),
                toResponse(institution.address()),
                institution.phone(),
                institution.email()
        );
    }

    private static PatientDataResponse toResponse(PatientData patient) {
        return new PatientDataResponse(
                patient.firstName(),
                patient.firstSurname(),
                patient.secondSurname(),
                patient.birthDate(),
                patient.sexCode(),
                patient.documentType(),
                patient.documentNumber(),
                patient.autonomicId(),
                toResponse(patient.address()),
                patient.phone(),
                patient.email()
        );
    }

    private static CareProcessResponse toResponse(CareProcess careProcess) {
        return new CareProcessResponse(
                careProcess.dischargeReason(),
                careProcess.admissionReason(),
                careProcess.admissionType(),
                careProcess.physicalExaminationSummary(),
                careProcess.laboratoryResultsSummary(),
                careProcess.imagingResultsSummary(),
                careProcess.otherTestsSummary(),
                careProcess.clinicalEvolution(),
                careProcess.primaryDiagnosisDescription(),
                careProcess.primaryDiagnosisCode(),
                toProcedureResponses(careProcess.procedures()),
                careProcess.dischargeTreatment(),
                careProcess.generalRecommendations(),
                careProcess.dischargeMedications(),
                toAllergyResponses(careProcess.allergies()),
                careProcess.followUpRecommendations()
        );
    }

    private static AddressResponse toResponse(Address address) {
        if (address == null) {
            return null;
        }
        return new AddressResponse(
                address.roadType(),
                address.roadName(),
                address.buildingNumber(),
                address.postalCode(),
                address.municipality(),
                address.province(),
                address.country()
        );
    }

    private static List<ProcedureResponse> toProcedureResponses(List<Procedure> procedures) {
        if (procedures == null) {
            return List.of();
        }
        return procedures.stream()
                .map(procedure -> new ProcedureResponse(procedure.description(), procedure.code()))
                .toList();
    }

    private static List<AllergyResponse> toAllergyResponses(List<Allergy> allergies) {
        if (allergies == null) {
            return List.of();
        }
        return allergies.stream()
                .map(allergy -> new AllergyResponse(allergy.description(), allergy.code()))
                .toList();
    }

    private static String fullName(PatientData patient) {
        return Stream.of(patient.firstName(), patient.firstSurname(), patient.secondSurname())
                .filter(value -> value != null && !value.isBlank())
                .reduce((left, right) -> left + " " + right)
                .orElse("");
    }
}
