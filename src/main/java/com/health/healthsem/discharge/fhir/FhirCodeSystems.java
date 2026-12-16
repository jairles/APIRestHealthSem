package com.health.healthsem.discharge.fhir;

/**
 * Sistemas de codificacion usados en el mapeo a FHIR R5.
 *
 * <p>TODO: confirmar las URLs canonicas (CIAS, tipo de documento) con el
 * alcance definitivo del TFG. Mientras tanto se usan sistemas locales
 * bajo {@code healthsem.example} que no colisionan con catalogos oficiales.
 */
public final class FhirCodeSystems {

    /** Identificador del informe de alta dentro del Bundle. */
    public static final String REPORT_IDENTIFIER = "https://healthsem.example/fhir/sid/discharge-report";

    /** Tipo de documento identificativo del paciente. */
    public static final String DOCUMENT_TYPE = "https://healthsem.example/fhir/sid/document-type";

    /** Codigo CIAS del centro emisor. */
    public static final String CIAS = "https://healthsem.example/fhir/sid/cias";

    /** Identificador autonomico del paciente (tarjeta sanitaria). */
    public static final String AUTONOMIC_ID = "https://healthsem.example/fhir/sid/autonomic-id";

    /** Numero de colegiado del profesional responsable. */
    public static final String PROFESSIONAL_ID = "https://healthsem.example/fhir/sid/professional-id";

    /** Identificador acto clínico */
    public static final String ENCOUNTER_ID = "https://healthsem.example/fhir/sid/encounter-id";

    /** Identificador acto clínico */
    public static final String CONDITION_ID = "https://healthsem.example/fhir/sid/condition-id";

    /** Codigos de alergia. TODO: usar el catalogo oficial que defina el TFG. */
    public static final String ALLERGY_CODE = "https://healthsem.example/fhir/sid/allergy-code";

    /** Tipos de encuentro (v3 ActCode: IMP, AMB, EMER...). */
    public static final String ACT_CODE = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

    /** Estado clinico de una condicion o alergia. */
    public static final String CONDITION_CLINICAL = "http://terminology.hl7.org/CodeSystem/condition-clinical";

    /** Grado de verificacion de una condicion. */
    public static final String CONDITION_VER_STATUS =
            "http://terminology.hl7.org/CodeSystem/condition-ver-status";

    /** Codigos de diagnostico y procedimiento CIE-10. */
    public static final String ICD10 = "http://hl7.org/fhir/sid/icd-10";

    /** Catalogo LOINC. */
    public static final String LOINC = "http://loinc.org";

    private FhirCodeSystems() {
    }
}
