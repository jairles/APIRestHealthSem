package com.health.healthsem.discharge;

/**
 * Direccion postal. Es opcional y se reutiliza tanto para el centro emisor
 * como para el domicilio del paciente.
 */
public record Address(
        String roadType,
        String roadName,
        String buildingNumber,
        String postalCode,
        String municipality,
        String province,
        String country
) {
}
