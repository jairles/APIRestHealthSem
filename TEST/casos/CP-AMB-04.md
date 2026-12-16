# CP-AMB-04 — Fechas imposibles: nacimiento posterior al informe, informe futuro y fecha inválida

| Campo | Valor |
|---|---|
| **ID** | CP-AMB-04 |
| **Categoría** | D. Situaciones ambiguas o de error (CP-AMB) |
| **Hospital de origen** | Hospital Sintético A (`CIAS-SINT-A`) |
| **Aspectos evaluados** | 3 · Validación estructural; 4 · Identificación de errores; 5 · Utilidad de la interfaz |
| **Veredicto esperado con la API actual** | Caso principal y variante de informe futuro: **rechazado `400` (`problem+json`)**; variante de fecha inexistente: **rechazado `400` por defecto de Spring (no `problem+json`)** |
| **Riesgo clínico si se pierde el significado** | **Medio** |

## 1. Descripción y objetivo de la prueba

Tres payloads con fechas imposibles:

1. **Caso principal** (`CP-AMB-04.json`): `patient.birthDate = "2025-06-13"`, posterior a
   `document.reportDateTime = "2025-06-12T10:30:00+02:00"`. Ambas fechas son individualmente
   válidas y pasadas respecto a la fecha actual, por lo que la única regla que falla es la
   coherencia entre ambas.
2. **Variante informe futuro** (`CP-AMB-04-informe-futuro.json`): `reportDateTime =
   "2030-01-15T10:00:00+01:00"`, fecha futura.
3. **Variante fecha inexistente** (`CP-AMB-04-fecha-invalida.json`): `reportDateTime =
   "2024-02-30T10:00:00+01:00"`; 30 de febrero no existe en el calendario.

Objetivo: comprobar que la API rechaza las fechas imposibles en los tres casos, que el error de
reglas de negocio (casos 1 y 2) es `application/problem+json` con mensaje por campo y que la
fecha de calendario inválida (caso 3) se rechaza aunque el cuerpo del error no sea RFC 9457.

## 2. Datos sintéticos y códigos

- Identidad, domicilio, contactos, centro y profesional **inventados**.
- Sin códigos clínicos en juego: la petición no llega a mapearse.
- `DNI` `00000016Q` sintético.

## 3. Entrada completa (JSON)

Caso principal: [`TEST/entradas/CP-AMB-04.json`](../entradas/CP-AMB-04.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-06-12T10:30:00+02:00",
    "responsibleProfessionalId": "COL-SINT-1023",
    "responsibleProfessionalName": "Dr. Pablo Aranda Gil",
    "responsibleService": "Medicina Interna"
  },
  "issuingInstitution": {
    "ciasCode": "CIAS-SINT-A",
    "centerName": "Hospital Sintético A",
    "address": {
      "roadType": "Calle",
      "roadName": "de la Salud",
      "buildingNumber": "10",
      "postalCode": "28001",
      "municipality": "Madrid",
      "province": "Madrid",
      "country": "ES"
    },
    "phone": "+34910000001",
    "email": "informes@hospital-sintetico-a.example"
  },
  "patient": {
    "firstName": "Álvaro",
    "firstSurname": "Prieto",
    "secondSurname": "Luna",
    "birthDate": "2025-06-13",
    "sexCode": "M",
    "documentType": "DNI",
    "documentNumber": "00000016Q",
    "address": {
      "roadType": "Calle",
      "roadName": "del Sol",
      "buildingNumber": "2",
      "postalCode": "28009",
      "municipality": "Madrid",
      "province": "Madrid",
      "country": "ES"
    },
    "phone": "+34600000018",
    "email": "alvaro.prieto@example.test"
  },
  "careProcess": {
    "dischargeReason": "Estabilidad clínica.",
    "admissionReason": "Cuadro febril agudo.",
    "admissionType": "URGENTE",
    "primaryDiagnosisDescription": "Síndrome febril agudo"
  }
}
```

Variante de informe futuro: [`TEST/entradas/CP-AMB-04-informe-futuro.json`](../entradas/CP-AMB-04-informe-futuro.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2030-01-15T10:00:00+01:00",
    "responsibleProfessionalId": "COL-SINT-1023",
    "responsibleProfessionalName": "Dr. Pablo Aranda Gil",
    "responsibleService": "Medicina Interna"
  },
  "issuingInstitution": {
    "ciasCode": "CIAS-SINT-A",
    "centerName": "Hospital Sintético A",
    "address": {
      "roadType": "Calle",
      "roadName": "de la Salud",
      "buildingNumber": "10",
      "postalCode": "28001",
      "municipality": "Madrid",
      "province": "Madrid",
      "country": "ES"
    },
    "phone": "+34910000001",
    "email": "informes@hospital-sintetico-a.example"
  },
  "patient": {
    "firstName": "Álvaro",
    "firstSurname": "Prieto",
    "secondSurname": "Luna",
    "birthDate": "1980-05-05",
    "sexCode": "M",
    "documentType": "DNI",
    "documentNumber": "00000016Q",
    "address": {
      "roadType": "Calle",
      "roadName": "del Sol",
      "buildingNumber": "2",
      "postalCode": "28009",
      "municipality": "Madrid",
      "province": "Madrid",
      "country": "ES"
    },
    "phone": "+34600000018",
    "email": "alvaro.prieto@example.test"
  },
  "careProcess": {
    "dischargeReason": "Estabilidad clínica.",
    "admissionReason": "Cuadro febril agudo.",
    "admissionType": "URGENTE",
    "primaryDiagnosisDescription": "Síndrome febril agudo"
  }
}
```

Variante de fecha inexistente: [`TEST/entradas/CP-AMB-04-fecha-invalida.json`](../entradas/CP-AMB-04-fecha-invalida.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2024-02-30T10:00:00+01:00",
    "responsibleProfessionalId": "COL-SINT-1023",
    "responsibleProfessionalName": "Dr. Pablo Aranda Gil",
    "responsibleService": "Medicina Interna"
  },
  "issuingInstitution": {
    "ciasCode": "CIAS-SINT-A",
    "centerName": "Hospital Sintético A",
    "address": {
      "roadType": "Calle",
      "roadName": "de la Salud",
      "buildingNumber": "10",
      "postalCode": "28001",
      "municipality": "Madrid",
      "province": "Madrid",
      "country": "ES"
    },
    "phone": "+34910000001",
    "email": "informes@hospital-sintetico-a.example"
  },
  "patient": {
    "firstName": "Álvaro",
    "firstSurname": "Prieto",
    "secondSurname": "Luna",
    "birthDate": "1980-05-05",
    "sexCode": "M",
    "documentType": "DNI",
    "documentNumber": "00000016Q",
    "address": {
      "roadType": "Calle",
      "roadName": "del Sol",
      "buildingNumber": "2",
      "postalCode": "28009",
      "municipality": "Madrid",
      "province": "Madrid",
      "country": "ES"
    },
    "phone": "+34600000018",
    "email": "alvaro.prieto@example.test"
  },
  "careProcess": {
    "dischargeReason": "Estabilidad clínica.",
    "admissionReason": "Cuadro febril agudo.",
    "admissionType": "URGENTE",
    "primaryDiagnosisDescription": "Síndrome febril agudo"
  }
}
```

## 4. Resultado esperado en FHIR R5

- **No se genera Bundle FHIR** en ninguno de los tres casos ni se llama al cliente FHIR.

### Respuesta del API

- **Caso principal:** `400 Bad Request`, `application/problem+json`:

```json
{
  "type": "about:blank",
  "title": "Validacion fallida",
  "status": 400,
  "detail": "La peticion contiene campos invalidos",
  "errors": [
    { "field": "birthDateConsistent", "message": "la fecha de nacimiento no puede ser posterior a la fecha del informe" }
  ]
}
```

- **Variante informe futuro:** `400 Bad Request`, `application/problem+json`, con

```json
{
  "type": "about:blank",
  "title": "Validacion fallida",
  "status": 400,
  "detail": "La peticion contiene campos invalidos",
  "errors": [
    { "field": "document.reportDateTime", "message": "la fecha y hora del informe no puede ser futura" }
  ]
}
```

- **Variante fecha inexistente:** `400 Bad Request` con el cuerpo de error por defecto de Spring
  Boot (sin `application/problem+json`, sin `errors` y sin indicar el campo), porque falla la
  conversión de `OffsetDateTime` antes de la validación.

### Brecha / comportamiento deseable

- Los dos primeros casos demuestran que las reglas de coherencia y de fecha futura funcionan y
  son comunicables.
- La variante `2024-02-30` evidencia la carencia conocida: el error de deserialización no sigue
  RFC 9457 ni explica que la fecha de calendario no existe. Lo deseable sería `400
  application/problem+json` con `field: document.reportDateTime` y mensaje de fecha inválida.

## 5. Errores y avisos

| Payload | Resultado esperado | Mensaje / observación |
|---|---|---|
| `CP-AMB-04.json` | `400 problem+json` | `birthDateConsistent`: `la fecha de nacimiento no puede ser posterior a la fecha del informe` |
| `CP-AMB-04-informe-futuro.json` | `400 problem+json` | `document.reportDateTime`: `la fecha y hora del informe no puede ser futura` |
| `CP-AMB-04-fecha-invalida.json` | `400` por defecto de Spring | Cuerpo no RFC 9457, sin campo (brecha) |

- **Avisos esperados:** ninguno (las peticiones se rechazan).

## 6. Criterio de aceptación

- [ ] Los tres payloads devuelven `400 Bad Request` y no generan Bundle ni llamada FHIR.
- [ ] El caso principal devuelve `application/problem+json` con el mensaje exacto de
      `birthDateConsistent`.
- [ ] La variante de informe futuro devuelve `application/problem+json` con el mensaje exacto de
      `document.reportDateTime`.
- [ ] **Criterio de calidad (hoy falla en la variante de fecha inexistente):** el error de
      `2024-02-30` debería ser `problem+json` e indicar el campo.

## 7. Riesgo clínico

**Medio.** Las fechas imposibles se rechazan y no se propagan al servidor FHIR, por lo que el
riesgo de pérdida de significado es bajo en los casos validados. En la variante de fecha
inexistente, el riesgo es de operación y trazabilidad: un error opaco puede llevar a correcciones
manuales erróneas o a reintentos sin saber qué campo falla.
