# CP-INC-03 — Fecha de nacimiento parcial y fecha sin zona horaria

| Campo | Valor |
|---|---|
| **ID** | CP-INC-03 |
| **Categoría** | B. Datos incompletos (CP-INC) |
| **Hospital de origen** | Hospital Sintético B (`CIAS-SINT-B`) |
| **Aspectos evaluados** | 3 · Validación estructural; 4 · Identificación de errores; 5 · Utilidad de la interfaz |
| **Veredicto esperado con la API actual** | **Rechazado** — `400 Bad Request` (error por defecto de Spring, **no** `problem+json`) |
| **Riesgo clínico si se pierde el significado** | **Bajo** |

## 1. Descripción y objetivo de la prueba

Paciente de 40 años con dolor lumbar mecánico. La fecha de nacimiento se envía con precisión
parcial de mes/año (`"1985-03"`), tal como la exportan algunos sistemas que no recuerdan el día.
El resto del informe es válido. Se incluye además una variante con `reportDateTime` sin offset
(`"2025-03-19T11:45:00"`).

Objetivo: comprobar que el API no acepta fechas parciales o sin zona horaria (no debe inventar
día ni desplazamiento), que rechaza la petición con `400` y evaluar la calidad del error que
recibe el cliente.

## 2. Datos sintéticos y códigos

- Identidad y contactos **inventados**; centro y profesional ficticios.
- Diagnóstico: **CIE-10 real `M54.5`** (*Lumbago*). En el caso actual no llega a mapearse porque
  falla la deserialización.
- `DNI` `00000006Y` sintético.

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-INC-03.json`](../entradas/CP-INC-03.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-03-19T11:45:00+01:00",
    "responsibleProfessionalId": "COL-SINT-2013",
    "responsibleProfessionalName": "Dr. Jordi Camps Roca",
    "responsibleService": "Urgencias"
  },
  "issuingInstitution": {
    "ciasCode": "CIAS-SINT-B",
    "centerName": "Hospital Sintético B",
    "address": {
      "roadType": "Avinguda",
      "roadName": "de la Ciència",
      "buildingNumber": "25",
      "postalCode": "08002",
      "municipality": "Barcelona",
      "province": "Barcelona",
      "country": "ES"
    },
    "phone": "+34930000002",
    "email": "informes@hospital-sintetico-b.example"
  },
  "patient": {
    "firstName": "Miquel",
    "firstSurname": "Ferrer",
    "secondSurname": "Solà",
    "birthDate": "1985-03",
    "sexCode": "M",
    "documentType": "DNI",
    "documentNumber": "00000006Y"
  },
  "careProcess": {
    "dischargeReason": "Dolor lumbar controlado y deambulación conservada.",
    "admissionReason": "Dolor lumbar agudo tras esfuerzo físico.",
    "admissionType": "URGENTE",
    "primaryDiagnosisDescription": "Dolor lumbar mecánico",
    "primaryDiagnosisCode": "M54.5"
  }
}
```

Variante de fecha sin offset (mismo informe, `birthDate` válida `1985-03-02`):
[`TEST/entradas/CP-INC-03-reportdatetime-sin-offset.json`](../entradas/CP-INC-03-reportdatetime-sin-offset.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-03-19T11:45:00",
    "responsibleProfessionalId": "COL-SINT-2013",
    "responsibleProfessionalName": "Dr. Jordi Camps Roca",
    "responsibleService": "Urgencias"
  },
  "issuingInstitution": {
    "ciasCode": "CIAS-SINT-B",
    "centerName": "Hospital Sintético B",
    "address": {
      "roadType": "Avinguda",
      "roadName": "de la Ciència",
      "buildingNumber": "25",
      "postalCode": "08002",
      "municipality": "Barcelona",
      "province": "Barcelona",
      "country": "ES"
    },
    "phone": "+34930000002",
    "email": "informes@hospital-sintetico-b.example"
  },
  "patient": {
    "firstName": "Miquel",
    "firstSurname": "Ferrer",
    "secondSurname": "Solà",
    "birthDate": "1985-03-02",
    "sexCode": "M",
    "documentType": "DNI",
    "documentNumber": "00000006Y"
  },
  "careProcess": {
    "dischargeReason": "Dolor lumbar controlado y deambulación conservada.",
    "admissionReason": "Dolor lumbar agudo tras esfuerzo físico.",
    "admissionType": "URGENTE",
    "primaryDiagnosisDescription": "Dolor lumbar mecánico",
    "primaryDiagnosisCode": "M54.5"
  }
}
```

## 4. Resultado esperado en FHIR R5

- **No se genera Bundle FHIR** ni se llama al cliente FHIR: la deserialización de Jackson falla
  antes de la validación y del servicio.

### Respuesta del API

- `400 Bad Request` con el cuerpo de error por defecto de Spring Boot
  (`timestamp`, `status`, `error`, `path`), **sin** `Content-Type: application/problem+json` y
  **sin** lista `errors` ni identificación del campo.
- Causa técnica: `LocalDate` no puede parsear `"1985-03"`; en la variante, `OffsetDateTime` no
  puede parsear `"2025-03-19T11:45:00"`.

### Brecha / comportamiento deseable

- El rechazo es correcto; la **presentación del error es insuficiente** para el cliente: no es
  RFC 9457 y no indica qué campo ni qué formato se espera. Lo deseable sería `400
  application/problem+json` con un error del tipo
  `"patient.birthDate: fecha incompleta; se espera yyyy-MM-dd"` o
  `"document.reportDateTime: falta el offset horario (ISO-8601 con offset)"`.

## 5. Errores y avisos

- **Errores esperados:** rechazo `400` por fallo de conversión de fecha.
- **Errores actuales:** cuerpo opaco sin `problem+json` y sin campo señalado (carencia conocida
  del proyecto).
- **Avisos esperados:** ninguno (la petición se rechaza).

## 6. Criterio de aceptación

- [ ] `400 Bad Request` para `"birthDate": "1985-03"`.
- [ ] `400 Bad Request` para `"reportDateTime": "2025-03-19T11:45:00"`.
- [ ] No se crea informe ni se genera Bundle.
- [ ] **Criterio de calidad (hoy falla):** el error debería ser `application/problem+json` e
      identificar el campo y el formato esperado.

## 7. Riesgo clínico

**Bajo.** No hay datos clínicos involucrados ni pérdida de información: la petición no llega a
procesarse. El riesgo es operativo (el sistema origen no sabe qué corregir sin revisar logs), no
asistencial.
