package com.health.healthsem.discharge.fhir;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduce los errores de comunicacion con el servidor FHIR al formato
 * RFC 9457 del API.
 */
@RestControllerAdvice
public class FhirServerExceptionHandler {

    @ExceptionHandler(FhirServerException.class)
    public ProblemDetail handleFhirServerException(FhirServerException ex) {
        HttpStatus status = ex.isUnavailable()
                ? HttpStatus.SERVICE_UNAVAILABLE
                : HttpStatus.BAD_GATEWAY;

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
        problem.setTitle(ex.isUnavailable()
                ? "Servidor FHIR no disponible"
                : "El servidor FHIR rechazo el informe");

        if (ex.getFhirStatus() != null) {
            problem.setProperty("fhirStatus", ex.getFhirStatus());
        }
        if (!ex.getIssues().isEmpty()) {
            problem.setProperty("errors", ex.getIssues());
        }
        return problem;
    }
}
