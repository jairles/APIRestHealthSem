package com.health.healthsem.discharge.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;

/**
 * Procedimiento realizado. Se exige descripcion o codigo, pero no ambos.
 */
public record ProcedureRequest(

        @Size(max = 2000, message = "la descripcion del procedimiento no puede superar 2000 caracteres")
        String description,

        @Size(max = 40, message = "el codigo del procedimiento no puede superar 40 caracteres")
        String code
) {

    @AssertTrue(message = "el procedimiento debe informar descripcion o codigo")
    @JsonIgnore
    public boolean isDescriptionOrCodeInformed() {
        return hasText(description) || hasText(code);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
