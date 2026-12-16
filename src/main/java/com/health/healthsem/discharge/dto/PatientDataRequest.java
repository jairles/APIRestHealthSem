package com.health.healthsem.discharge.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.health.healthsem.discharge.SexCode;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

/**
 * Datos del paciente. El nombre, primer apellido, fecha de nacimiento, sexo y
 * documento identificativo son obligatorios.
 */
public record PatientDataRequest(

        @NotBlank(message = "el nombre del paciente es obligatorio")
        @Size(max = 120, message = "el nombre del paciente no puede superar 120 caracteres")
        String firstName,

        @NotBlank(message = "el primer apellido del paciente es obligatorio")
        @Size(max = 120, message = "el primer apellido no puede superar 120 caracteres")
        String firstSurname,

        @Size(max = 120, message = "el segundo apellido no puede superar 120 caracteres")
        String secondSurname,

        @NotNull(message = "la fecha de nacimiento es obligatoria")
        @PastOrPresent(message = "la fecha de nacimiento no puede ser futura")
        LocalDate birthDate,

        @NotNull(message = "el sexo/genero del paciente es obligatorio")
        SexCode sexCode,

        @NotBlank(message = "el tipo de documento identificativo es obligatorio")
        @Size(max = 40, message = "el tipo de documento no puede superar 40 caracteres")
        String documentType,

        @NotBlank(message = "el numero de documento identificativo es obligatorio")
        @Size(max = 40, message = "el numero de documento no puede superar 40 caracteres")
        String documentNumber,

        @Size(max = 40, message = "el codigo autonomico no puede superar 40 caracteres")
        String autonomicId,

        @Valid
        AddressRequest address,

        @Size(max = 30, message = "el telefono del paciente no puede superar 30 caracteres")
        String phone,

        @Email(message = "el correo del paciente no tiene un formato valido")
        @Size(max = 254, message = "el correo del paciente no puede superar 254 caracteres")
        String email
) {

    @AssertTrue(message = "la direccion del paciente, si se informa, debe tener al menos un campo")
    @JsonIgnore
    public boolean isAddressConsistent() {
        return address == null || address.hasContent();
    }
}
