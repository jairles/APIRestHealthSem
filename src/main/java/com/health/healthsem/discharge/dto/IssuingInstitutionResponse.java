package com.health.healthsem.discharge.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Institucion emisora en la respuesta.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record IssuingInstitutionResponse(
        String ciasCode,
        String centerName,
        AddressResponse address,
        String phone,
        String email
) {
}
