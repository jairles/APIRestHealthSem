package com.health.healthsem.discharge.fhir;

import java.util.List;

/**
 * Error al comunicarse con el servidor FHIR.
 *
 * <p>Distingue entre un rechazo del servidor (con su codigo HTTP y los
 * diagnosticos del {@code OperationOutcome}) y un fallo de conexion.
 */
public class FhirServerException extends RuntimeException {

    private final Integer fhirStatus;
    private final List<String> issues;
    private final boolean unavailable;

    private FhirServerException(
            String message,
            Integer fhirStatus,
            List<String> issues,
            boolean unavailable,
            Throwable cause
    ) {
        super(message, cause);
        this.fhirStatus = fhirStatus;
        this.issues = List.copyOf(issues);
        this.unavailable = unavailable;
    }

    public static FhirServerException rejected(int fhirStatus, List<String> issues) {
        String message = issues.isEmpty()
                ? "El servidor FHIR rechazo el informe (HTTP %d)".formatted(fhirStatus)
                : "El servidor FHIR rechazo el informe (HTTP %d): %s"
                        .formatted(fhirStatus, String.join("; ", issues));
        return new FhirServerException(message, fhirStatus, issues, false, null);
    }

    public static FhirServerException unavailable(String serverUrl, Throwable cause) {
        return new FhirServerException(
                "No se pudo conectar con el servidor FHIR en " + serverUrl,
                null,
                List.of(),
                true,
                cause);
    }

    public Integer getFhirStatus() {
        return fhirStatus;
    }

    public List<String> getIssues() {
        return issues;
    }

    public boolean isUnavailable() {
        return unavailable;
    }
}
