# CP-INC-01 — Faltan campos obligatorios en documento, paciente y proceso

| Campo | Valor |
|---|---|
| **ID** | CP-INC-01 |
| **Categoría** | B. Datos incompletos (CP-INC) |
| **Hospital de origen** | Hospital Sintético A (`CIAS-SINT-A`) |
| **Aspectos evaluados** | 3 · Validación estructural; 4 · Identificación de errores; 5 · Utilidad de la interfaz |
| **Veredicto esperado con la API actual** | **Rechazado** — `400 Bad Request` (`application/problem+json`) |
| **Riesgo clínico si se pierde el significado** | **Bajo** |

## 1. Descripción y objetivo de la prueba

Informe de un varón de 54 años con dolor abdominal inespecífico en el que se han omitido tres
campos obligatorios de forma deliberada:

1. `document.responsibleService` (servicio o unidad responsable).
2. `patient.sexCode` (sexo/género).
3. `careProcess.primaryDiagnosisDescription` (descripción del diagnóstico principal).

El resto de campos obligatorios y varios opcionales sí están presentes, de modo que la prueba
aísla la validación estructural sin ruido de otros errores.

Objetivo: comprobar que la API rechaza el informe, que no se genera Bundle ni se intenta enviar
nada al servidor FHIR, que el error es RFC 9457 (`application/problem+json`) y que el cliente
recibe un mensaje en español por cada campo ausente que permita corregir la petición.

## 2. Datos sintéticos y códigos

- Identidad, domicilio y contactos **inventados**; profesional y centro ficticios.
- No hay diagnóstico codificado ni alergias; no se requiere ningún código clínico real.
- El `DNI` `00000004G` es un documento sintético de prueba.

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-INC-01.json`](../entradas/CP-INC-01.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-06-18T10:00:00+02:00",
    "responsibleProfessionalId": "COL-SINT-1011",
    "responsibleProfessionalName": "Dra. Marta Ibáñez Soler"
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
    "firstName": "Tomás",
    "firstSurname": "Vega",
    "secondSurname": "Ruiz",
    "birthDate": "1971-05-20",
    "documentType": "DNI",
    "documentNumber": "00000004G",
    "address": {
      "roadType": "Calle",
      "roadName": "de la Estación",
      "buildingNumber": "5",
      "postalCode": "28007",
      "municipality": "Madrid",
      "province": "Madrid",
      "country": "ES"
    },
    "phone": "+34600000006",
    "email": "tomas.vega@example.test"
  },
  "careProcess": {
    "dischargeReason": "Estabilidad clínica y tolerancia oral adecuada.",
    "admissionReason": "Dolor abdominal inespecífico de 24 horas de evolución.",
    "admissionType": "URGENTE",
    "physicalExaminationSummary": "Abdomen blando y depresible, sin signos de irritación peritoneal.",
    "laboratoryResultsSummary": "Hemograma y bioquímica dentro de rangos normales.",
    "dischargeTreatment": "Paracetamol 1 g cada 8 horas si dolor.",
    "generalRecommendations": "Dieta blanda e hidratación. Acudir a urgencias si empeoramiento del dolor o fiebre."
  }
}
```

## 4. Resultado esperado en FHIR R5

- **No se genera Bundle FHIR** ni se invoca al `FhirServerClient`; la validación de Jakarta
  ocurre antes del servicio y del repositorio.

### Respuesta del API

- `400 Bad Request`, `Content-Type: application/problem+json`.
- Cuerpo (orden de `errors` no garantizado):

```json
{
  "type": "about:blank",
  "title": "Validacion fallida",
  "status": 400,
  "detail": "La peticion contiene campos invalidos",
  "errors": [
    { "field": "document.responsibleService", "message": "el servicio o unidad responsable es obligatorio" },
    { "field": "patient.sexCode", "message": "el sexo/genero del paciente es obligatorio" },
    { "field": "careProcess.primaryDiagnosisDescription", "message": "la descripcion del diagnostico principal es obligatoria" }
  ]
}
```

### Brecha / comportamiento deseable

- El contrato de error es correcto. Como mejora, los nombres de campo se exponen en inglés
  (`responsibleService`) mientras los mensajes están en español; es coherente con el contrato
  pero puede resultar confuso para un cliente externo.

## 5. Errores y avisos

Errores esperados (los tres deben aparecer):

| Campo | Mensaje esperado |
|---|---|
| `document.responsibleService` | `el servicio o unidad responsable es obligatorio` |
| `patient.sexCode` | `el sexo/genero del paciente es obligatorio` |
| `careProcess.primaryDiagnosisDescription` | `la descripcion del diagnostico principal es obligatoria` |

- **Avisos esperados:** ninguno.

## 6. Criterio de aceptación

- [ ] HTTP `400 Bad Request` con `Content-Type: application/problem+json`.
- [ ] `title = "Validacion fallida"` y `detail = "La peticion contiene campos invalidos"`.
- [ ] `errors` contiene exactamente los tres pares campo/mensaje de la tabla anterior.
- [ ] No se crea informe en el repositorio, no se genera Bundle y no se llama al cliente FHIR.
- [ ] El mensaje permite saber al cliente **qué** campo corregir y **por qué**.

## 7. Riesgo clínico

**Bajo.** El rechazo impide persistir o enviar un informe incompleto; no hay pérdida silenciosa
de información. La utilidad depende de que el cliente muestre los mensajes por campo, lo que
este caso sí permite verificar.
