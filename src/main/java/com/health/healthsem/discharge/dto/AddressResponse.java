package com.health.healthsem.discharge.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Direccion postal en la respuesta.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AddressResponse(
        String roadType,
        String roadName,
        String buildingNumber,
        String postalCode,
        String municipality,
        String province,
        String country
) {
}
