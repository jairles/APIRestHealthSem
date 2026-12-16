package com.health.healthsem.discharge.dto;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

/**
 * Datos del documento de alta. Todos los campos son obligatorios.
 */
public record DocumentDataRequest(

        @NotBlank(message = "el tipo de informe es obligatorio")
        @Size(max = 100, message = "el tipo de informe no puede superar 100 caracteres")
        String reportType,

        @NotNull(message = "la fecha y hora del informe es obligatoria")
        @PastOrPresent(message = "la fecha y hora del informe no puede ser futura")
        OffsetDateTime reportDateTime,

        @NotBlank(message = "el identificador del profesional responsable es obligatorio")
        @Size(max = 40, message = "el identificador del profesional no puede superar 40 caracteres")
        String responsibleProfessionalId,

        @NotBlank(message = "el nombre del profesional responsable es obligatorio")
        @Size(max = 160, message = "el nombre del profesional no puede superar 160 caracteres")
        String responsibleProfessionalName,

        @NotBlank(message = "el servicio o unidad responsable es obligatorio")
        @Size(max = 160, message = "el servicio o unidad no puede superar 160 caracteres")
        String responsibleService
) {
}
