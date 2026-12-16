package com.health.healthsem.discharge.fhir;

import java.lang.reflect.Method;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.hl7.fhir.r5.model.Address;
import org.hl7.fhir.r5.model.AllergyIntolerance;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.CodeableConcept;
import org.hl7.fhir.r5.model.CodeableReference;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.Composition;
import org.hl7.fhir.r5.model.Condition;
import org.hl7.fhir.r5.model.ContactPoint;
import org.hl7.fhir.r5.model.DateType;
import org.hl7.fhir.r5.model.Encounter;
import org.hl7.fhir.r5.model.Enumerations;
import org.hl7.fhir.r5.model.ExtendedContactDetail;
import org.hl7.fhir.r5.model.HumanName;
import org.hl7.fhir.r5.model.Identifier;
import org.hl7.fhir.r5.model.MedicationStatement;
import org.hl7.fhir.r5.model.Narrative;
import org.hl7.fhir.r5.model.Organization;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Period;
import org.hl7.fhir.r5.model.Practitioner;
import org.hl7.fhir.r5.model.Procedure;
import org.hl7.fhir.r5.model.Reference;
import org.hl7.fhir.r5.model.Resource;
import org.hl7.fhir.r5.model.Bundle.HTTPVerb;

import com.health.healthsem.discharge.Allergy;
import com.health.healthsem.discharge.CareProcess;
import com.health.healthsem.discharge.DischargeReport;
import com.health.healthsem.discharge.DocumentData;
import com.health.healthsem.discharge.IssuingInstitution;
import com.health.healthsem.discharge.PatientData;
import com.health.healthsem.discharge.SexCode;

/**
 * Mapea un informe de alta al Bundle FHIR R5 que se enviara al servidor.
 *
 * <p>El Bundle es de tipo {@code transaction}: la primera entrada es la
 * {@code Composition} de cabecera y el resto de recursos (Patient,
 * Organization, Encounter, Condition, Procedure, AllergyIntolerance,
 * MedicationStatement...) se anaden en las fases del mapeo. Cada entrada lleva
 * su {@code request} para que el servidor FHIR la procese.
 */
public final class FhirBundleMapper {

    private FhirBundleMapper() {
    }

    public static Bundle toBundle(DischargeReport report) {
        Bundle bundle = new Bundle();
        bundle.setId(report.id().toString());
        bundle.setType(Bundle.BundleType.TRANSACTION);
        bundle.setIdentifier(new Identifier()
                .setSystem(FhirCodeSystems.REPORT_IDENTIFIER)
                .setValue(report.id().toString()));

        Date reportDate = toReportDate(report);
        if (reportDate != null) {
            bundle.setTimestamp(reportDate);
        }

        Reference patientRef = FhirReferences.reference(report.id(), "Patient");
        Reference organizationRef = FhirReferences.reference(report.id(), "Organization");
        Reference practitionerRef = FhirReferences.reference(report.id(), "Practitioner");
        Reference encounterRef = FhirReferences.reference(report.id(), "Encounter");

        if (report.patient() != null) {
            addEntry(bundle, patientRef.getReference(), toPatient(report.patient()));
        }
        if (report.issuingInstitution() != null) {
            addEntry(bundle, organizationRef.getReference(), toOrganization(report.issuingInstitution()));
        }
        if (hasPractitioner(report.document())) {
            addEntry(bundle, practitionerRef.getReference(), toPractitioner(report.document()));
        }
        if (report.careProcess() != null) {
            CareProcess careProcess = report.careProcess();
            addEntry(bundle, encounterRef.getReference(),
                    toEncounter(report, patientRef, organizationRef, practitionerRef));

            if (hasDiagnosis(careProcess)) {
                addEntry(bundle, FhirReferences.urn(report.id(), "Condition"),
                        toCondition(careProcess, patientRef, encounterRef));
            }
            addProcedures(bundle, report, careProcess, patientRef, encounterRef);
            addAllergies(bundle, report, careProcess, patientRef, encounterRef, reportDate);
            addMedications(bundle, report, careProcess, patientRef, encounterRef, reportDate);
        }

        // La Composition se mantiene al inicio para conservar el orden logico
        // del documento dentro del Bundle transaction.
        Reference authorRef = toAuthorReference(report, organizationRef, practitionerRef);
        if (authorRef != null && reportDate != null) {
            Composition composition = toComposition(
                    report, patientRef, authorRef, organizationRef, encounterRef, reportDate);

            Bundle.BundleEntryComponent compositionEntry = new Bundle.BundleEntryComponent()
                    .setFullUrl(FhirReferences.urn(report.id(), "Composition"))
                    .setResource(composition);
            compositionEntry.getRequest()
                    .setMethod(HTTPVerb.POST)
                    .setUrl("Composition");

            bundle.getEntry().add(0, compositionEntry);
        }

        return bundle;
    }

    private static Identifier firstIdentifier(Resource resource) {
        if (resource == null) {
            return null;
        }
        try {
            Method method = resource.getClass().getMethod("getIdentifierFirstRep");
            return (Identifier) method.invoke(resource);
        } catch (NoSuchMethodException e) {
            return null;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void addEntry(Bundle bundle, String fullUrl, Resource resource) {
        Identifier identifier = firstIdentifier(resource);
        Bundle.BundleEntryComponent entry = bundle.addEntry()
                .setFullUrl(fullUrl)
                .setResource(resource);

        if (identifier != null
                && !isBlank(identifier.getSystem())
                && !isBlank(identifier.getValue())) {
            entry.getRequest()
                    .setMethod(HTTPVerb.PUT)
                    .setUrl(resource.fhirType() + "?identifier="
                            + identifier.getSystem() + "|" + identifier.getValue());
        } else {
            entry.getRequest()
                    .setMethod(HTTPVerb.POST)
                    .setUrl(resource.fhirType());
        }
    }

    private static Patient toPatient(PatientData data) {
        Patient patient = new Patient();

        addIdentifier(patient, FhirCodeSystems.DOCUMENT_TYPE, data.documentType(), data.documentNumber());
        addIdentifier(patient, FhirCodeSystems.AUTONOMIC_ID, null, data.autonomicId());

        patient.addName(toHumanName(data));

        if (data.sexCode() != null) {
            patient.setGender(toAdministrativeGender(data.sexCode()));
        }
        if (data.birthDate() != null) {
            patient.setBirthDateElement(new DateType(data.birthDate().toString()));
        }
        if (data.address() != null) {
            patient.addAddress(toAddress(data.address()).setUse(Address.AddressUse.HOME));
        }

        ContactPoint phone = toContactPoint(ContactPoint.ContactPointSystem.PHONE, data.phone());
        if (phone != null) {
            patient.addTelecom(phone);
        }
        ContactPoint email = toContactPoint(ContactPoint.ContactPointSystem.EMAIL, data.email());
        if (email != null) {
            patient.addTelecom(email);
        }

        return patient;
    }

    private static Organization toOrganization(IssuingInstitution institution) {
        Organization organization = new Organization();

        if (!isBlank(institution.ciasCode())) {
            organization.addIdentifier(new Identifier()
                    .setSystem(FhirCodeSystems.CIAS)
                    .setValue(institution.ciasCode()));
        }
        if (!isBlank(institution.centerName())) {
            organization.setName(institution.centerName());
        }

        // En R5 la direccion y los contactos del centro viven en contact
        // (ExtendedContactDetail), no en campos propios de Organization.
        ExtendedContactDetail contact = organization.addContact();
        if (institution.address() != null) {
            contact.setAddress(toAddress(institution.address()));
        }
        ContactPoint phone = toContactPoint(ContactPoint.ContactPointSystem.PHONE, institution.phone());
        if (phone != null) {
            contact.addTelecom(phone);
        }
        ContactPoint email = toContactPoint(ContactPoint.ContactPointSystem.EMAIL, institution.email());
        if (email != null) {
            contact.addTelecom(email);
        }

        return organization;
    }

    private static Practitioner toPractitioner(DocumentData document) {
        Practitioner practitioner = new Practitioner();

        if (!isBlank(document.responsibleProfessionalId())) {
            practitioner.addIdentifier(new Identifier()
                    .setSystem(FhirCodeSystems.PROFESSIONAL_ID)
                    .setValue(document.responsibleProfessionalId()));
        }
        if (!isBlank(document.responsibleProfessionalName())) {
            practitioner.addName(new HumanName()
                    .setUse(HumanName.NameUse.OFFICIAL)
                    .setText(document.responsibleProfessionalName()));
        }

        return practitioner;
    }

    private static Encounter toEncounter(
            DischargeReport report,
            Reference patientRef,
            Reference organizationRef,
            Reference practitionerRef
    ) {
        DocumentData document = report.document();
        CareProcess careProcess = report.careProcess();

        Encounter encounter = new Encounter()
                .setStatus(Enumerations.EncounterStatus.COMPLETED)
                .setSubject(patientRef)
                .setServiceProvider(organizationRef);

        // encounter.addIdentifier(new Identifier()
        //         .setSystem(FhirCodeSystems.ENCOUNTER_ID)
        //         .setValue(UUID.randomUUID().toString()));

        CodeableConcept encounterClass = toEncounterClass(careProcess.admissionType());
        if (encounterClass != null) {
            encounter.addClass_(encounterClass);
        }
        if (hasPractitioner(document)) {
            encounter.addParticipant().setActor(practitionerRef);
        }
        if (document != null && !isBlank(document.responsibleService())) {
            encounter.addServiceType(new CodeableReference(
                    new CodeableConcept().setText(document.responsibleService())));
        }
        if (!isBlank(careProcess.admissionReason())) {
            encounter.addReason().addValue(new CodeableReference(
                    new CodeableConcept().setText(careProcess.admissionReason())));
        }

        Date reportDate = toReportDate(report);
        if (reportDate != null) {
            encounter.setActualPeriod(new Period().setEnd(reportDate));
        }

        return encounter;
    }

    private static Condition toCondition(CareProcess careProcess, Reference patientRef, Reference encounterRef) {
        Condition condition = new Condition()
                .setClinicalStatus(activeClinicalStatus())
                .setVerificationStatus(confirmedVerificationStatus())
                .setSubject(patientRef)
                .setEncounter(encounterRef);

        // condition.addIdentifier(new Identifier()
        //         .setSystem(FhirCodeSystems.CONDITION_ID)
        //         .setValue(UUID.randomUUID().toString()));

        CodeableConcept code = toCodeableConcept(
                careProcess.primaryDiagnosisCode(),
                careProcess.primaryDiagnosisDescription(),
                FhirCodeSystems.ICD10);
        if (code.hasCoding() || code.hasText()) {
            condition.setCode(code);
        }

        return condition;
    }

    private static Procedure toProcedure(
            com.health.healthsem.discharge.Procedure source,
            Reference patientRef,
            Reference encounterRef
    ) {

        return new Procedure()
                .setStatus(Enumerations.EventStatus.COMPLETED)
                .setCode(toCodeableConcept(source.code(), source.description(), FhirCodeSystems.ICD10))
                .setSubject(patientRef)
                .setEncounter(encounterRef);
    }

    private static AllergyIntolerance toAllergyIntolerance(
            Allergy source,
            Reference patientRef,
            Reference encounterRef,
            Date recordedDate
    ) {
        AllergyIntolerance allergy = new AllergyIntolerance()
                .setClinicalStatus(activeClinicalStatus())
                .setCode(toCodeableConcept(source.code(), source.description(), FhirCodeSystems.ALLERGY_CODE))
                .setPatient(patientRef)
                .setEncounter(encounterRef);

        if (recordedDate != null) {
            allergy.setRecordedDate(recordedDate);
        }

        return allergy;
    }

    private static MedicationStatement toMedicationStatement(
            String medication,
            Reference patientRef,
            Reference encounterRef,
            Date assertedDate
    ) {
        MedicationStatement statement = new MedicationStatement()
                .setStatus(MedicationStatement.MedicationStatementStatusCodes.RECORDED)
                .setMedication(new CodeableReference(new CodeableConcept().setText(medication)))
                .setSubject(patientRef)
                .setEncounter(encounterRef);

        if (assertedDate != null) {
            statement.setDateAsserted(assertedDate);
        }

        return statement;
    }

    private static Reference toAuthorReference(
            DischargeReport report,
            Reference organizationRef,
            Reference practitionerRef
    ) {
        if (hasPractitioner(report.document())) {
            return practitionerRef;
        }
        if (report.issuingInstitution() != null) {
            return organizationRef;
        }
        return null;
    }

    private static Composition toComposition(
            DischargeReport report,
            Reference patientRef,
            Reference authorRef,
            Reference organizationRef,
            Reference encounterRef,
            Date reportDate
    ) {
        Composition composition = new Composition()
                .setStatus(Enumerations.CompositionStatus.FINAL)
                .setType(new CodeableConcept().addCoding(
                        new Coding(FhirCodeSystems.LOINC, "18842-5", "Discharge summary")))
                .setDate(reportDate)
                .setTitle("Informe de alta hospitalaria");

        if (report.patient() != null) {
            composition.addSubject(patientRef);
        }
        composition.addAuthor(authorRef);
        if (report.issuingInstitution() != null) {
            composition.setCustodian(organizationRef);
        }
        if (report.careProcess() != null) {
            composition.setEncounter(encounterRef);
            addSections(composition, report.careProcess());
        }

        return composition;
    }

    private static void addSections(Composition composition, CareProcess careProcess) {
        addSection(composition, "Motivo de ingreso", careProcess.admissionReason());
        addSection(composition, "Motivo de alta", careProcess.dischargeReason());
        addSection(composition, "Diagnóstico principal", careProcess.primaryDiagnosisDescription());
        addSection(composition, "Exploración física", careProcess.physicalExaminationSummary());
        addSection(composition, "Resultados de laboratorio", careProcess.laboratoryResultsSummary());
        addSection(composition, "Resultados de imagen", careProcess.imagingResultsSummary());
        addSection(composition, "Otras pruebas", careProcess.otherTestsSummary());
        addSection(composition, "Evolución clínica", careProcess.clinicalEvolution());
        addSection(composition, "Tratamiento al alta", careProcess.dischargeTreatment());
        addSection(composition, "Recomendaciones generales", careProcess.generalRecommendations());
        addSection(composition, "Seguimiento", careProcess.followUpRecommendations());
    }

    private static void addSection(Composition composition, String title, String text) {
        if (isBlank(text)) {
            return;
        }
        composition.addSection()
                .setTitle(title)
                .setText(toNarrative(text));
    }

    private static Narrative toNarrative(String text) {
        Narrative narrative = new Narrative()
                .setStatus(Narrative.NarrativeStatus.GENERATED);
        narrative.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\"><p>"
                + escapeXml(text) + "</p></div>");
        return narrative;
    }

    private static String escapeXml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private static void addProcedures(
            Bundle bundle,
            DischargeReport report,
            CareProcess careProcess,
            Reference patientRef,
            Reference encounterRef
    ) {
        List<com.health.healthsem.discharge.Procedure> procedures = careProcess.procedures();
        for (int i = 0; i < procedures.size(); i++) {
            var procedure = procedures.get(i);
            if (procedure == null) {
                continue;
            }
            addEntry(bundle,
                    FhirReferences.urn(report.id(), "Procedure", i),
                    toProcedure(procedure, patientRef, encounterRef));
        }
    }

    private static void addAllergies(
            Bundle bundle,
            DischargeReport report,
            CareProcess careProcess,
            Reference patientRef,
            Reference encounterRef,
            Date reportDate
    ) {
        List<Allergy> allergies = careProcess.allergies();
        for (int i = 0; i < allergies.size(); i++) {
            var allergy = allergies.get(i);
            if (allergy == null) {
                continue;
            }
            addEntry(bundle,
                    FhirReferences.urn(report.id(), "AllergyIntolerance", i),
                    toAllergyIntolerance(allergy, patientRef, encounterRef, reportDate));
        }
    }

    private static void addMedications(
            Bundle bundle,
            DischargeReport report,
            CareProcess careProcess,
            Reference patientRef,
            Reference encounterRef,
            Date reportDate
    ) {
        List<String> medications = careProcess.dischargeMedications();
        for (int i = 0; i < medications.size(); i++) {
            String medication = medications.get(i);
            if (isBlank(medication)) {
                continue;
            }
            addEntry(bundle,
                    FhirReferences.urn(report.id(), "MedicationStatement", i),
                    toMedicationStatement(medication, patientRef, encounterRef, reportDate));
        }
    }

    private static void addIdentifier(Patient patient, String system, String typeText, String value) {
        if (isBlank(value)) {
            return;
        }
        Identifier identifier = new Identifier()
                .setSystem(system)
                .setValue(value);
        if (!isBlank(typeText)) {
            identifier.setType(new CodeableConcept().setText(typeText));
        }
        patient.addIdentifier(identifier);
    }

    private static HumanName toHumanName(PatientData data) {
        HumanName name = new HumanName().setUse(HumanName.NameUse.OFFICIAL);

        String family = joinNonBlank(data.firstSurname(), data.secondSurname());
        if (!family.isEmpty()) {
            name.setFamily(family);
        }
        if (!isBlank(data.firstName())) {
            name.addGiven(data.firstName());
        }
        return name;
    }

    private static Enumerations.AdministrativeGender toAdministrativeGender(SexCode sexCode) {
        return switch (sexCode) {
            case M -> Enumerations.AdministrativeGender.MALE;
            case F -> Enumerations.AdministrativeGender.FEMALE;
            case O -> Enumerations.AdministrativeGender.OTHER;
            case U -> Enumerations.AdministrativeGender.UNKNOWN;
        };
    }

    private static Address toAddress(com.health.healthsem.discharge.Address source) {
        Address address = new Address();

        String line = joinNonBlank(source.roadType(), source.roadName(), source.buildingNumber());
        if (!line.isEmpty()) {
            address.addLine(line);
        }
        if (!isBlank(source.postalCode())) {
            address.setPostalCode(source.postalCode());
        }
        if (!isBlank(source.municipality())) {
            address.setCity(source.municipality());
        }
        if (!isBlank(source.province())) {
            address.setState(source.province());
        }
        if (!isBlank(source.country())) {
            address.setCountry(source.country());
        }
        return address;
    }

    private static CodeableConcept toCodeableConcept(String code, String text, String system) {
        CodeableConcept concept = new CodeableConcept();
        if (!isBlank(text)) {
            concept.setText(text);
        }
        if (!isBlank(code)) {
            concept.addCoding(new Coding(system, code, isBlank(text) ? null : text));
        }
        return concept;
    }

    private static CodeableConcept toEncounterClass(String admissionType) {
        if (isBlank(admissionType)) {
            return null;
        }
        String normalized = admissionType.toUpperCase(Locale.ROOT);
        String code;
        String display;
        if (normalized.contains("URG")) {
            code = "EMER";
            display = "emergency";
        } else if (normalized.contains("HOSP") || normalized.contains("INGRES") || normalized.contains("INTERNA")) {
            code = "IMP";
            display = "inpatient encounter";
        } else if (normalized.contains("CONSUL") || normalized.contains("AMBUL")) {
            code = "AMB";
            display = "ambulatory";
        } else {
            return null;
        }
        return new CodeableConcept().addCoding(new Coding(FhirCodeSystems.ACT_CODE, code, display));
    }

    private static CodeableConcept activeClinicalStatus() {
        return new CodeableConcept().addCoding(
                new Coding(FhirCodeSystems.CONDITION_CLINICAL, "active", "Active"));
    }

    private static CodeableConcept confirmedVerificationStatus() {
        return new CodeableConcept().addCoding(
                new Coding(FhirCodeSystems.CONDITION_VER_STATUS, "confirmed", "Confirmed"));
    }

    private static ContactPoint toContactPoint(ContactPoint.ContactPointSystem system, String value) {
        if (isBlank(value)) {
            return null;
        }
        return new ContactPoint()
                .setSystem(system)
                .setValue(value);
    }

    private static Date toReportDate(DischargeReport report) {
        if (report.document() == null || report.document().reportDateTime() == null) {
            return null;
        }
        return Date.from(report.document().reportDateTime().toInstant());
    }

    private static boolean hasPractitioner(DocumentData document) {
        return document != null
                && (!isBlank(document.responsibleProfessionalId())
                        || !isBlank(document.responsibleProfessionalName()));
    }

    private static boolean hasDiagnosis(CareProcess careProcess) {
        return !isBlank(careProcess.primaryDiagnosisCode())
                || !isBlank(careProcess.primaryDiagnosisDescription());
    }

    private static String joinNonBlank(String... values) {
        return Stream.of(values)
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim)
                .collect(Collectors.joining(" "));
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
