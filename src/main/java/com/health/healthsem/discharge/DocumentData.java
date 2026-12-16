package com.health.healthsem.discharge;

import java.time.OffsetDateTime;

/**
 * Identificacion y metadatos del documento de alta.
 */
public record DocumentData(
        String reportType,
        OffsetDateTime reportDateTime,
        String responsibleProfessionalId,
        String responsibleProfessionalName,
        String responsibleService
) {
}
