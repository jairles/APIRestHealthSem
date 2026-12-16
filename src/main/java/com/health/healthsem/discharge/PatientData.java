package com.health.healthsem.discharge;

import java.time.LocalDate;

/**
 * Datos identificativos y de contacto del paciente.
 */
public record PatientData(
        String firstName,
        String firstSurname,
        String secondSurname,
        LocalDate birthDate,
        SexCode sexCode,
        String documentType,
        String documentNumber,
        String autonomicId,
        Address address,
        String phone,
        String email
) {
}
