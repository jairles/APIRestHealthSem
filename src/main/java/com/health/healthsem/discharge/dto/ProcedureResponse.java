package com.health.healthsem.discharge.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Procedimiento realizado en la respuesta.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProcedureResponse(
        String description,
        String code
) {
}
