package com.health.healthsem.discharge.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;

/**
 * Alergia conocida. Se exige descripcion o codigo, pero no ambos.
 */
public record AllergyRequest(

        @Size(max = 2000, message = "la descripcion de la alergia no puede superar 2000 caracteres")
        String description,

        @Size(max = 40, message = "el codigo de la alergia no puede superar 40 caracteres")
        String code
) {

    @AssertTrue(message = "la alergia debe informar descripcion o codigo")
    @JsonIgnore
    public boolean isDescriptionOrCodeInformed() {
        return hasText(description) || hasText(code);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
