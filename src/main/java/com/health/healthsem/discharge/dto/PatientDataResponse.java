package com.health.healthsem.discharge.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.health.healthsem.discharge.SexCode;

/**
 * Datos del paciente en la respuesta.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PatientDataResponse(
        String firstName,
        String firstSurname,
        String secondSurname,
        LocalDate birthDate,
        SexCode sexCode,
        String documentType,
        String documentNumber,
        String autonomicId,
        AddressResponse address,
        String phone,
        String email
) {
}
