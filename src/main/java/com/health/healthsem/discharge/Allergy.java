package com.health.healthsem.discharge;

/**
 * Alergia conocida del paciente. Al menos uno de los dos campos debe estar
 * informado; la validacion se hace en el DTO.
 */
public record Allergy(
        String description,
        String code
) {
}
