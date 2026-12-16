package com.health.healthsem.discharge.dto;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Datos del documento en la respuesta.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DocumentDataResponse(
        String reportType,
        OffsetDateTime reportDateTime,
        String responsibleProfessionalId,
        String responsibleProfessionalName,
        String responsibleService
) {
}
