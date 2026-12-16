package com.health.healthsem.discharge.fhir;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.hl7.fhir.r5.model.Reference;

/**
 * Genera referencias internas del Bundle en formato {@code urn:uuid:...}.
 * El UUID se deriva de forma determinista del informe y del tipo de recurso,
 * de modo que las referencias entre recursos resuelven sin necesidad de
 * enviar antes cada recurso al servidor FHIR.
 */
public final class FhirReferences {

    private static final String URN_UUID_PREFIX = "urn:uuid:";

    private FhirReferences() {
    }

    /** URN de un recurso unico por informe (Patient, Organization, Encounter...). */
    public static String urn(UUID reportId, String resourceType) {
        return urn(reportId, resourceType, null);
    }

    /** URN de un recurso repetible (Procedure, AllergyIntolerance...). */
    public static String urn(UUID reportId, String resourceType, int index) {
        return urn(reportId, resourceType, Integer.valueOf(index));
    }

    private static String urn(UUID reportId, String resourceType, Integer index) {
        String seed = reportId + ":" + resourceType + (index == null ? "" : ":" + index);
        UUID derived = UUID.nameUUIDFromBytes(seed.getBytes(StandardCharsets.UTF_8));
        return URN_UUID_PREFIX + derived;
    }

    /** Referencia FHIR que apunta al URN del recurso indicado. */
    public static Reference reference(UUID reportId, String resourceType) {
        return reference(reportId, resourceType, null);
    }

    /** Referencia FHIR que apunta al URN de un recurso repetible. */
    public static Reference reference(UUID reportId, String resourceType, int index) {
        return reference(reportId, resourceType, Integer.valueOf(index));
    }

    private static Reference reference(UUID reportId, String resourceType, Integer index) {
        Reference reference = new Reference();
        reference.setReference(urn(reportId, resourceType, index));
        return reference;
    }
}
