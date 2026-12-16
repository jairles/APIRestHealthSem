package com.health.healthsem.discharge;

/**
 * Procedimiento realizado durante el proceso asistencial. Al menos uno de
 * los dos campos debe estar informado; la validacion se hace en el DTO.
 */
public record Procedure(
        String description,
        String code
) {
}
