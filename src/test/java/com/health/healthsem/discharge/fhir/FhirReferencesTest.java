package com.health.healthsem.discharge.fhir;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.hl7.fhir.r5.model.Reference;
import org.junit.jupiter.api.Test;

class FhirReferencesTest {

    private static final UUID REPORT_ID = UUID.fromString("3f2b8c1d-4a5e-4f6a-8b7c-9d0e1f2a3b4c");

    @Test
    void derivesStableUrnForSameResource() {
        String first = FhirReferences.urn(REPORT_ID, "Patient");
        String second = FhirReferences.urn(REPORT_ID, "Patient");

        assertThat(first).startsWith("urn:uuid:");
        assertThat(first).isEqualTo(second);
    }

    @Test
    void distinguishesResourceTypeAndIndex() {
        String patient = FhirReferences.urn(REPORT_ID, "Patient");
        String organization = FhirReferences.urn(REPORT_ID, "Organization");
        String firstProcedure = FhirReferences.urn(REPORT_ID, "Procedure", 0);
        String secondProcedure = FhirReferences.urn(REPORT_ID, "Procedure", 1);

        assertThat(patient).isNotEqualTo(organization);
        assertThat(firstProcedure).isNotEqualTo(secondProcedure);
    }

    @Test
    void referencePointsToUrn() {
        Reference reference = FhirReferences.reference(REPORT_ID, "Encounter");

        assertThat(reference.getReference()).isEqualTo(FhirReferences.urn(REPORT_ID, "Encounter"));
    }
}
