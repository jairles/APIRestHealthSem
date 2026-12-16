package com.health.healthsem.discharge.dto;

import jakarta.validation.constraints.Size;

/**
 * Direccion postal opcional. Si el objeto se envia, debe tener al menos un
 * campo informado; esa regla se comprueba en el DTO padre.
 */
public record AddressRequest(

        @Size(max = 50, message = "el tipo de via no puede superar 50 caracteres")
        String roadType,

        @Size(max = 200, message = "el nombre de la via no puede superar 200 caracteres")
        String roadName,

        @Size(max = 30, message = "el numero del inmueble no puede superar 30 caracteres")
        String buildingNumber,

        @Size(max = 20, message = "el codigo postal no puede superar 20 caracteres")
        String postalCode,

        @Size(max = 120, message = "el municipio no puede superar 120 caracteres")
        String municipality,

        @Size(max = 120, message = "la provincia no puede superar 120 caracteres")
        String province,

        @Size(max = 100, message = "el pais no puede superar 100 caracteres")
        String country
) {

    /**
     * Indica si la direccion tiene al menos un campo con contenido.
     */
    public boolean hasContent() {
        return hasText(roadType)
                || hasText(roadName)
                || hasText(buildingNumber)
                || hasText(postalCode)
                || hasText(municipality)
                || hasText(province)
                || hasText(country);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
