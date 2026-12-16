package com.health.healthsem.discharge.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Alergia conocida en la respuesta.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AllergyResponse(
        String description,
        String code
) {
}
