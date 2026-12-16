package com.health.healthsem.discharge.fhir;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.parser.IParser;
import org.hl7.fhir.r5.model.AllergyIntolerance;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.Composition;
import org.hl7.fhir.r5.model.Condition;
import org.hl7.fhir.r5.model.ContactPoint;
import org.hl7.fhir.r5.model.Encounter;
import org.hl7.fhir.r5.model.Enumerations;
import org.hl7.fhir.r5.model.MedicationStatement;
import org.hl7.fhir.r5.model.Narrative;
import org.hl7.fhir.r5.model.Organization;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Practitioner;
import org.hl7.fhir.r5.model.Procedure;
import org.hl7.fhir.r5.model.Resource;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.api.Test;

import com.health.healthsem.discharge.Address;
import com.health.healthsem.discharge.Allergy;
import com.health.healthsem.discharge.CareProcess;
import com.health.healthsem.discharge.DischargeReport;
import com.health.healthsem.discharge.DocumentData;
import com.health.healthsem.discharge.IssuingInstitution;
import com.health.healthsem.discharge.PatientData;
import com.health.healthsem.discharge.SexCode;

class FhirBundleMapperTest {

    private static final OffsetDateTime REPORT_DATE_TIME = OffsetDateTime.parse("2026-05-01T10:15:30+02:00");
    private static final LocalDate BIRTH_DATE = LocalDate.parse("1980-02-03");

    @Test
    void buildsTransactionBundleShell() {
        DischargeReport report = sampleReport();

        Bundle bundle = FhirBundleMapper.toBundle(report);

        assertThat(bundle.getId()).isEqualTo(report.id().toString());
        assertThat(bundle.getType()).isEqualTo(Bundle.BundleType.TRANSACTION);
        assertThat(bundle.getIdentifier().getSystem()).isEqualTo(FhirCodeSystems.REPORT_IDENTIFIER);
        assertThat(bundle.getIdentifier().getValue()).isEqualTo(report.id().toString());
        assertThat(bundle.getTimestamp()).isEqualTo(Date.from(REPORT_DATE_TIME.toInstant()));
        assertThat(bundle.getEntry()).isNotEmpty();
        assertThat(bundle.getEntry().get(0).getFullUrl())
                .isEqualTo(FhirReferences.urn(report.id(), "Composition"));
        assertThat(bundle.getEntry().get(1).getFullUrl())
                .isEqualTo(FhirReferences.urn(report.id(), "Patient"));
    }

    @Test
    void buildsRequestForEveryEntry() {
        DischargeReport report = sampleReport();
        Bundle bundle = FhirBundleMapper.toBundle(report);

        Bundle.BundleEntryComponent composition = bundle.getEntry().get(0);
        assertThat(composition.getRequest().getMethod()).isEqualTo(Bundle.HTTPVerb.POST);
        assertThat(composition.getRequest().getUrl()).isEqualTo("Composition");

        Bundle.BundleEntryComponent patient = bundle.getEntry().get(1);
        assertThat(patient.getRequest().getMethod()).isEqualTo(Bundle.HTTPVerb.PUT);
        assertThat(patient.getRequest().getUrl())
                .isEqualTo("Patient?identifier=" + FhirCodeSystems.DOCUMENT_TYPE + "|00000000T");

        Bundle.BundleEntryComponent organization = entry(bundle, "Organization");
        assertThat(organization.getRequest().getMethod()).isEqualTo(Bundle.HTTPVerb.PUT);
        assertThat(organization.getRequest().getUrl())
                .isEqualTo("Organization?identifier=" + FhirCodeSystems.CIAS + "|CIAS-1");

        Bundle.BundleEntryComponent practitioner = entry(bundle, "Practitioner");
        assertThat(practitioner.getRequest().getMethod()).isEqualTo(Bundle.HTTPVerb.PUT);
        assertThat(practitioner.getRequest().getUrl())
                .isEqualTo("Practitioner?identifier=" + FhirCodeSystems.PROFESSIONAL_ID + "|PROF-1");

        Bundle.BundleEntryComponent encounter = entry(bundle, "Encounter");
        assertThat(encounter.getRequest().getMethod()).isEqualTo(Bundle.HTTPVerb.POST);
        assertThat(encounter.getRequest().getUrl()).isEqualTo("Encounter");

        Bundle.BundleEntryComponent procedure = entry(bundle, "Procedure");
        assertThat(procedure.getRequest().getMethod()).isEqualTo(Bundle.HTTPVerb.POST);
        assertThat(procedure.getRequest().getUrl()).isEqualTo("Procedure");
    }

    @Test
    void mapsPatientResource() {
        DischargeReport report = sampleReport();

        Patient patient = patient(FhirBundleMapper.toBundle(report));

        assertThat(patient.getNameFirstRep().getUse()).isEqualTo(org.hl7.fhir.r5.model.HumanName.NameUse.OFFICIAL);
        assertThat(patient.getNameFirstRep().getFamily()).isEqualTo("Garcia Lopez");
        assertThat(patient.getNameFirstRep().getGiven()).hasSize(1);
        assertThat(patient.getNameFirstRep().getGiven().get(0).getValue()).isEqualTo("Ana");
        assertThat(patient.getGender()).isEqualTo(Enumerations.AdministrativeGender.FEMALE);
        assertThat(patient.getBirthDateElement().getValueAsString()).isEqualTo("1980-02-03");

        assertThat(patient.getIdentifier()).hasSize(2);
        assertThat(patient.getIdentifier().get(0).getSystem()).isEqualTo(FhirCodeSystems.DOCUMENT_TYPE);
        assertThat(patient.getIdentifier().get(0).getValue()).isEqualTo("00000000T");
        assertThat(patient.getIdentifier().get(0).getType().getText()).isEqualTo("DNI");
        assertThat(patient.getIdentifier().get(1).getSystem()).isEqualTo(FhirCodeSystems.AUTONOMIC_ID);
        assertThat(patient.getIdentifier().get(1).getValue()).isEqualTo("AN-1");

        var address = patient.getAddressFirstRep();
        assertThat(address.getUse().toCode()).isEqualTo("home");
        assertThat(address.getLine()).extracting(StringType::getValue).containsExactly("Calle Sintetica 1");
        assertThat(address.getPostalCode()).isEqualTo("28001");
        assertThat(address.getCity()).isEqualTo("Madrid");
        assertThat(address.getState()).isEqualTo("Madrid");
        assertThat(address.getCountry()).isEqualTo("ES");

        assertThat(patient.getTelecom()).hasSize(2);
        assertThat(patient.getTelecom().get(0).getSystem()).isEqualTo(ContactPoint.ContactPointSystem.PHONE);
        assertThat(patient.getTelecom().get(0).getValue()).isEqualTo("+34600000000");
        assertThat(patient.getTelecom().get(1).getSystem()).isEqualTo(ContactPoint.ContactPointSystem.EMAIL);
        assertThat(patient.getTelecom().get(1).getValue()).isEqualTo("paciente@example.org");
    }

    @Test
    void mapsPatientWithOnlyMandatoryFields() {
        PatientData minimal = new PatientData(
                "Ana",
                "Garcia",
                null,
                BIRTH_DATE,
                SexCode.U,
                "DNI",
                "00000000T",
                null,
                null,
                null,
                null);
        DischargeReport report = DischargeReport.create(
                new DocumentData("DISCHARGE_SUMMARY", REPORT_DATE_TIME, null, null, null),
                null,
                minimal,
                null);

        Patient patient = patient(FhirBundleMapper.toBundle(report));

        assertThat(patient.getNameFirstRep().getFamily()).isEqualTo("Garcia");
        assertThat(patient.getGender()).isEqualTo(Enumerations.AdministrativeGender.UNKNOWN);
        assertThat(patient.getIdentifier()).hasSize(1);
        assertThat(patient.getAddress()).isEmpty();
        assertThat(patient.getTelecom()).isEmpty();
    }

    @Test
    void mapsOrganizationResource() {
        DischargeReport report = sampleReport();

        Organization organization = (Organization) resource(FhirBundleMapper.toBundle(report), "Organization", 0);

        assertThat(organization.getIdentifierFirstRep().getSystem()).isEqualTo(FhirCodeSystems.CIAS);
        assertThat(organization.getIdentifierFirstRep().getValue()).isEqualTo("CIAS-1");
        assertThat(organization.getName()).isEqualTo("Hospital Sintetico");

        var contact = organization.getContactFirstRep();
        assertThat(contact.getAddress().getCity()).isEqualTo("Madrid");
        assertThat(contact.getTelecom()).hasSize(2);
        assertThat(contact.getTelecom().get(0).getSystem()).isEqualTo(ContactPoint.ContactPointSystem.PHONE);
        assertThat(contact.getTelecom().get(0).getValue()).isEqualTo("+34900000000");
        assertThat(contact.getTelecom().get(1).getSystem()).isEqualTo(ContactPoint.ContactPointSystem.EMAIL);
        assertThat(contact.getTelecom().get(1).getValue()).isEqualTo("centro@example.org");
    }

    @Test
    void mapsPractitionerResource() {
        DischargeReport report = sampleReport();

        Practitioner practitioner = (Practitioner) resource(FhirBundleMapper.toBundle(report), "Practitioner", 0);

        assertThat(practitioner.getIdentifierFirstRep().getSystem()).isEqualTo(FhirCodeSystems.PROFESSIONAL_ID);
        assertThat(practitioner.getIdentifierFirstRep().getValue()).isEqualTo("PROF-1");
        assertThat(practitioner.getNameFirstRep().getText()).isEqualTo("Profesional Sintetico");
    }

    @Test
    void mapsEncounterResource() {
        DischargeReport report = sampleReport();

        Encounter encounter = (Encounter) resource(FhirBundleMapper.toBundle(report), "Encounter", 0);

        assertThat(encounter.getStatus()).isEqualTo(Enumerations.EncounterStatus.COMPLETED);
        assertThat(encounter.getClass_FirstRep().getCodingFirstRep().getSystem())
                .isEqualTo(FhirCodeSystems.ACT_CODE);
        assertThat(encounter.getClass_FirstRep().getCodingFirstRep().getCode()).isEqualTo("IMP");
        assertThat(encounter.getSubject().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Patient"));
        assertThat(encounter.getServiceProvider().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Organization"));
        assertThat(encounter.getParticipantFirstRep().getActor().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Practitioner"));
        assertThat(encounter.getServiceTypeFirstRep().getConcept().getText()).isEqualTo("Cardiologia");
        assertThat(encounter.getReasonFirstRep().getValueFirstRep().getConcept().getText())
                .isEqualTo("Dolor toracico");
        assertThat(encounter.getActualPeriod().getEnd()).isEqualTo(Date.from(REPORT_DATE_TIME.toInstant()));
    }

    @Test
    void mapsConditionResource() {
        DischargeReport report = sampleReport();

        Condition condition = (Condition) resource(FhirBundleMapper.toBundle(report), "Condition", 0);

        assertThat(condition.getClinicalStatus().getCodingFirstRep().getSystem())
                .isEqualTo(FhirCodeSystems.CONDITION_CLINICAL);
        assertThat(condition.getClinicalStatus().getCodingFirstRep().getCode()).isEqualTo("active");
        assertThat(condition.getVerificationStatus().getCodingFirstRep().getCode()).isEqualTo("confirmed");
        assertThat(condition.getCode().getText()).isEqualTo("Infarto agudo de miocardio");
        assertThat(condition.getCode().getCodingFirstRep().getSystem()).isEqualTo(FhirCodeSystems.ICD10);
        assertThat(condition.getCode().getCodingFirstRep().getCode()).isEqualTo("I21.9");
        assertThat(condition.getSubject().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Patient"));
        assertThat(condition.getEncounter().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Encounter"));
    }

    @Test
    void mapsProcedureResources() {
        DischargeReport report = sampleReport();
        Bundle bundle = FhirBundleMapper.toBundle(report);

        Procedure first = (Procedure) resource(bundle, "Procedure", 0);
        Procedure second = (Procedure) resource(bundle, "Procedure", 1);

        assertThat(first.getStatus()).isEqualTo(Enumerations.EventStatus.COMPLETED);
        assertThat(first.getCode().getText()).isEqualTo("Cateterismo");
        assertThat(first.getCode().getCodingFirstRep().getSystem()).isEqualTo(FhirCodeSystems.ICD10);
        assertThat(first.getCode().getCodingFirstRep().getCode()).isEqualTo("4A02X4Z");
        assertThat(first.getSubject().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Patient"));
        assertThat(first.getEncounter().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Encounter"));
        assertThat(second.getCode().getText()).isEqualTo("Angioplastia");

        assertThat(procedureFullUrls(bundle)).containsExactly(
                FhirReferences.urn(report.id(), "Procedure", 0),
                FhirReferences.urn(report.id(), "Procedure", 1));
    }

    @Test
    void mapsAllergyIntoleranceResource() {
        DischargeReport report = sampleReport();

        AllergyIntolerance allergy =
                (AllergyIntolerance) resource(FhirBundleMapper.toBundle(report), "AllergyIntolerance", 0);

        assertThat(allergy.getClinicalStatus().getCodingFirstRep().getCode()).isEqualTo("active");
        assertThat(allergy.getCode().getText()).isEqualTo("Penicilina");
        assertThat(allergy.getCode().getCodingFirstRep().getSystem())
                .isEqualTo(FhirCodeSystems.ALLERGY_CODE);
        assertThat(allergy.getCode().getCodingFirstRep().getCode()).isEqualTo("373270004");
        assertThat(allergy.getPatient().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Patient"));
        assertThat(allergy.getEncounter().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Encounter"));
        assertThat(allergy.getRecordedDate()).isEqualTo(Date.from(REPORT_DATE_TIME.toInstant()));
    }

    @Test
    void mapsMedicationStatementResources() {
        DischargeReport report = sampleReport();
        Bundle bundle = FhirBundleMapper.toBundle(report);

        MedicationStatement first = (MedicationStatement) resource(bundle, "MedicationStatement", 0);
        MedicationStatement second = (MedicationStatement) resource(bundle, "MedicationStatement", 1);

        assertThat(first.getStatus()).isEqualTo(MedicationStatement.MedicationStatementStatusCodes.RECORDED);
        assertThat(first.getMedication().getConcept().getText()).isEqualTo("Paracetamol 1 g");
        assertThat(first.getSubject().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Patient"));
        assertThat(first.getEncounter().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Encounter"));
        assertThat(first.getDateAsserted()).isEqualTo(Date.from(REPORT_DATE_TIME.toInstant()));
        assertThat(second.getMedication().getConcept().getText()).isEqualTo("Omeprazol 20 mg");
    }

    @Test
    void addsCompositionAsFirstEntry() {
        DischargeReport report = sampleReport();
        Bundle bundle = FhirBundleMapper.toBundle(report);

        assertThat(bundle.getEntry().get(0).getFullUrl())
                .isEqualTo(FhirReferences.urn(report.id(), "Composition"));

        Composition composition = (Composition) bundle.getEntry().get(0).getResource();

        assertThat(composition.getStatus()).isEqualTo(Enumerations.CompositionStatus.FINAL);
        assertThat(composition.getType().getCodingFirstRep().getSystem()).isEqualTo(FhirCodeSystems.LOINC);
        assertThat(composition.getType().getCodingFirstRep().getCode()).isEqualTo("18842-5");
        assertThat(composition.getDate()).isEqualTo(Date.from(REPORT_DATE_TIME.toInstant()));
        assertThat(composition.getTitle()).isEqualTo("Informe de alta hospitalaria");
        assertThat(composition.getSubjectFirstRep().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Patient"));
        assertThat(composition.getAuthorFirstRep().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Practitioner"));
        assertThat(composition.getCustodian().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Organization"));
        assertThat(composition.getEncounter().getReference())
                .isEqualTo(FhirReferences.urn(report.id(), "Encounter"));
    }

    @Test
    void mapsNarrativeSections() {
        Composition composition =
                (Composition) FhirBundleMapper.toBundle(sampleReport()).getEntry().get(0).getResource();

        assertThat(composition.getSection())
                .extracting(Composition.SectionComponent::getTitle)
                .containsExactly(
                        "Motivo de ingreso",
                        "Motivo de alta",
                        "Diagnóstico principal",
                        "Exploración física",
                        "Resultados de laboratorio",
                        "Resultados de imagen",
                        "Otras pruebas",
                        "Evolución clínica",
                        "Tratamiento al alta",
                        "Recomendaciones generales",
                        "Seguimiento");

        Composition.SectionComponent evolution = composition.getSection().stream()
                .filter(section -> "Evolución clínica".equals(section.getTitle()))
                .findFirst()
                .orElseThrow();
        assertThat(evolution.getText().getStatus()).isEqualTo(Narrative.NarrativeStatus.GENERATED);
        assertThat(evolution.getText().getDivAsString())
                .contains("Evolucion favorable")
                .contains("http://www.w3.org/1999/xhtml");
    }

    @Test
    void escapesNarrativeText() {
        DischargeReport report = DischargeReport.create(
                new DocumentData("DISCHARGE_SUMMARY", REPORT_DATE_TIME, "PROF-1", "Profesional Sintetico", null),
                new IssuingInstitution("CIAS-1", "Hospital Sintetico", null, null, null),
                new PatientData("Ana", "Garcia", null, BIRTH_DATE, SexCode.F, "DNI", "00000000T",
                        null, null, null, null),
                new CareProcess(
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        "Texto <b> & sintetico",
                        null,
                        null,
                        List.of(),
                        null,
                        null,
                        List.of(),
                        List.of(),
                        null));

        Composition composition =
                (Composition) FhirBundleMapper.toBundle(report).getEntry().get(0).getResource();

        assertThat(composition.getSectionFirstRep().getTitle()).isEqualTo("Evolución clínica");
        assertThat(composition.getSectionFirstRep().getText().getDivAsString())
                .contains("Texto &lt;b&gt; &amp; sintetico");
    }

    @Test
    void serializesBundleAsJson() {
        Bundle bundle = FhirBundleMapper.toBundle(sampleReport());
        IParser parser = FhirContext.forR5().newJsonParser();

        String json = parser.encodeResourceToString(bundle);

        assertThat(json)
                .contains("\"resourceType\":\"Bundle\"")
                .contains("\"Composition\"")
                .contains("\"Patient\"");
        Bundle parsed = parser.parseResource(Bundle.class, json);
        assertThat(parsed.getType()).isEqualTo(Bundle.BundleType.TRANSACTION);
        assertThat(parsed.getEntry()).hasSize(bundle.getEntry().size());
        assertThat(parsed.getEntry())
                .allSatisfy(entry -> {
                    assertThat(entry.getRequest()).isNotNull();
                    assertThat(entry.getRequest().getMethod()).isNotNull();
                    assertThat(entry.getRequest().getUrl()).isNotBlank();
                });
    }

    private static Bundle.BundleEntryComponent entry(Bundle bundle, String resourceType) {
        return bundle.getEntry().stream()
                .filter(entry -> resourceType.equals(entry.getResource().fhirType()))
                .findFirst()
                .orElseThrow();
    }

    private static List<String> procedureFullUrls(Bundle bundle) {
        return bundle.getEntry().stream()
                .filter(entry -> "Procedure".equals(entry.getResource().fhirType()))
                .map(Bundle.BundleEntryComponent::getFullUrl)
                .toList();
    }

    private static Resource resource(Bundle bundle, String resourceType, int index) {
        return bundle.getEntry().stream()
                .map(Bundle.BundleEntryComponent::getResource)
                .filter(resource -> resourceType.equals(resource.fhirType()))
                .toList()
                .get(index);
    }

    private static Patient patient(Bundle bundle) {
        return (Patient) resource(bundle, "Patient", 0);
    }

    private static DischargeReport sampleReport() {
        Address address = new Address("Calle", "Sintetica", "1", "28001", "Madrid", "Madrid", "ES");
        return DischargeReport.create(
                new DocumentData(
                        "DISCHARGE_SUMMARY",
                        REPORT_DATE_TIME,
                        "PROF-1",
                        "Profesional Sintetico",
                        "Cardiologia"),
                new IssuingInstitution(
                        "CIAS-1",
                        "Hospital Sintetico",
                        address,
                        "+34900000000",
                        "centro@example.org"),
                new PatientData(
                        "Ana",
                        "Garcia",
                        "Lopez",
                        BIRTH_DATE,
                        SexCode.F,
                        "DNI",
                        "00000000T",
                        "AN-1",
                        address,
                        "+34600000000",
                        "paciente@example.org"),
                new CareProcess(
                        "Mejoria clinica",
                        "Dolor toracico",
                        "INGRESO",
                        "Exploracion sin hallazgos",
                        "Troponinas elevadas",
                        "Sin alteraciones",
                        "Electrocardiograma alterado",
                        "Evolucion favorable",
                        "Infarto agudo de miocardio",
                        "I21.9",
                        List.of(
                                new com.health.healthsem.discharge.Procedure("Cateterismo", "4A02X4Z"),
                                new com.health.healthsem.discharge.Procedure("Angioplastia", "02703DZ")),
                        "Tratamiento sintetico",
                        "Reposo relativo",
                        List.of("Paracetamol 1 g", "Omeprazol 20 mg"),
                        List.of(new Allergy("Penicilina", "373270004")),
                        "Revision en 30 dias"));
    }
}
