package com.health.healthsem.discharge;

/**
 * Centro sanitario que emite el informe de alta.
 */
public record IssuingInstitution(
        String ciasCode,
        String centerName,
        Address address,
        String phone,
        String email
) {
}
