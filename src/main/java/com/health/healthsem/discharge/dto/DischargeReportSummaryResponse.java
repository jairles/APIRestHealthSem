package com.health.healthsem.discharge.dto;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Resumen que se devuelve en el listado paginado. Evita exponer datos
 * clinicos en una respuesta pensada para navegar por el listado.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DischargeReportSummaryResponse(
        UUID id,
        String reportType,
        OffsetDateTime reportDateTime,
        String patientFullName,
        String responsibleService,
        Instant createdAt,
        Instant updatedAt
) {
}
