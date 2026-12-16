package com.health.healthsem.discharge.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Centro sanitario emisor del informe. El codigo CIAS y la denominacion son
 * obligatorios; la direccion, el telefono y el correo son opcionales.
 */
public record IssuingInstitutionRequest(

        @NotBlank(message = "el codigo CIAS del centro es obligatorio")
        @Size(max = 40, message = "el codigo CIAS no puede superar 40 caracteres")
        String ciasCode,

        @NotBlank(message = "la denominacion del centro es obligatoria")
        @Size(max = 200, message = "la denominacion del centro no puede superar 200 caracteres")
        String centerName,

        @Valid
        AddressRequest address,

        @Size(max = 30, message = "el telefono del centro no puede superar 30 caracteres")
        String phone,

        @Email(message = "el correo del centro no tiene un formato valido")
        @Size(max = 254, message = "el correo del centro no puede superar 254 caracteres")
        String email
) {

    @AssertTrue(message = "la direccion del centro, si se informa, debe tener al menos un campo")
    @JsonIgnore
    public boolean isAddressConsistent() {
        return address == null || address.hasContent();
    }
}
