# CP-COM-04 — Cetoacidosis diabética en diabetes mellitus tipo 1

| Campo | Valor |
|---|---|
| **ID** | CP-COM-04 |
| **Categoría** | A. Datos completos (CP-COM) |
| **Hospital de origen** | Hospital Sintético C (`CIAS-SINT-C`) |
| **Aspectos evaluados** | 1 · Transformación FHIR R5; 2 · Significado clínico; 3 · Validación estructural |
| **Veredicto esperado con la API actual** | Aceptado — `201 Created` |
| **Riesgo clínico si se pierde el significado** | **Medio** |

## 1. Descripción y objetivo de la prueba

Varón de 45 años con diabetes mellitus tipo 1 que ingresa por cetoacidosis diabética. El informe
contiene la anamnesis, la exploración, una gasometría y analítica detalladas con unidades y
valores de referencia, radiografía, ECG y cultivos, evolución con fluidoterapia y perfusión de
insulina, transición a insulina basal-bolo y educación diabetológica, además de cuatro
medicamentos al alta y seguimiento estrecho.

Objetivo: verificar la transformación de valores ácido-base y metabólicos críticos en un informe
de endocrinología con tratamiento complejo, y comprobar que el documento de identidad no DNI
(`PASAPORTE`) y los identificadores se conservan correctamente.

## 2. Datos sintéticos y códigos

- Identidad, domicilio, teléfonos y correos **inventados**. Documento tipo `PASAPORTE` con número
  **inventado** `SINT-P-000045`.
- Diagnóstico: **CIE-10 real `E10.1`** (*Diabetes mellitus insulinodependiente con cetoacidosis*).
- Alergia: **código inventado a propósito `ALG-SINT-004`**.
- Procedimientos solo como descripción.

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-COM-04.json`](../entradas/CP-COM-04.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-08-09T18:15:00+02:00",
    "responsibleProfessionalId": "COL-SINT-3004",
    "responsibleProfessionalName": "Dr. Samuel Ortega Ledesma",
    "responsibleService": "Endocrinología y Nutrición"
  },
  "issuingInstitution": {
    "ciasCode": "CIAS-SINT-C",
    "centerName": "Hospital Sintético C",
    "address": {
      "roadType": "Avenida",
      "roadName": "del Mediterráneo",
      "buildingNumber": "300",
      "postalCode": "29001",
      "municipality": "Málaga",
      "province": "Málaga",
      "country": "ES"
    },
    "phone": "+34950000003",
    "email": "informes@hospital-sintetico-c.example"
  },
  "patient": {
    "firstName": "Diego",
    "firstSurname": "Herrera",
    "secondSurname": "Paz",
    "birthDate": "1980-03-11",
    "sexCode": "M",
    "documentType": "PASAPORTE",
    "documentNumber": "SINT-P-000045",
    "autonomicId": "AUT-SINT-3004",
    "address": {
      "roadType": "Avenida",
      "roadName": "de Andalucía",
      "buildingNumber": "300",
      "postalCode": "29001",
      "municipality": "Málaga",
      "province": "Málaga",
      "country": "ES"
    },
    "phone": "+34600000004",
    "email": "diego.herrera@example.test"
  },
  "careProcess": {
    "dischargeReason": "Estabilidad hemodinámica y metabólica, cetoacidosis resuelta, tolerancia oral y pauta de insulina ajustada.",
    "admissionReason": "Poliuria, polidipsia, náuseas y vómitos de 24 horas en paciente con diabetes mellitus tipo 1; glucemia capilar 480 mg/dL y cetonuria positiva.",
    "admissionType": "URGENTE",
    "physicalExaminationSummary": "TA 105/68 mmHg, FC 112 lpm, FR 26 rpm, T 36,9 °C, SatO2 98 %. Mucosas secas, respiración de Kussmaul leve, abdomen blando sin dolor a la palpación, sin focalidad neurológica.",
    "laboratoryResultsSummary": "Glucemia 480 mg/dL; pH arterial 7,18; PaCO2 24 mmHg; bicarbonato 9 mmol/L; anion gap 24 mmol/L; cetonemia 4,2 mmol/L; cetonuria +++; potasio 5,1 mmol/L; sodio corregido 134 mmol/L; creatinina 1,2 mg/dL; osmolalidad calculada 296 mOsm/kg; HbA1c 9,8 %.",
    "imagingResultsSummary": "Radiografía de tórax sin hallazgos agudos. No se realizaron otras pruebas de imagen.",
    "otherTestsSummary": "ECG en ritmo sinusal a 112 lpm, sin alteraciones del segmento ST. Hemocultivos y urocultivo sin crecimiento a las 48 horas.",
    "clinicalEvolution": "Ingreso en unidad de cuidados intermedios. Fluidoterapia con suero salino fisiológico 0,9 %, insulina regular en perfusión intravenosa y reposición de potasio. Resolución de la cetoacidosis en 14 horas; transición a insulina basal-bolo subcutánea y educación diabetológica. Alta al cuarto día.",
    "primaryDiagnosisDescription": "Diabetes mellitus tipo 1 con cetoacidosis diabética",
    "primaryDiagnosisCode": "E10.1",
    "procedures": [
      {
        "description": "Fluidoterapia intravenosa y perfusión de insulina"
      },
      {
        "description": "Gasometría arterial seriada"
      }
    ],
    "dischargeTreatment": "Insulina glargina 24 UI subcutáneas cada 24 horas. Insulina lispro 6 UI antes de cada comida principal. Corregir con insulina lispro según pauta de rescate. Metformina 850 mg cada 12 horas si tolerancia y función renal adecuadas.",
    "generalRecommendations": "Monitorización de glucemia capilar antes de comidas y al acostarse. Ajuste de insulina según pauta escrita. Hidratación y dieta equilibrada. Acudir a urgencias si vómitos, glucemia > 300 mg/dL persistente o cetonuria.",
    "dischargeMedications": [
      "Insulina glargina 100 UI/mL, 24 UI subcutáneas cada 24 horas",
      "Insulina lispro 100 UI/mL, 6 UI subcutáneas antes de cada comida principal",
      "Insulina lispro 100 UI/mL, pauta de rescate según glucemia capilar",
      "Metformina 850 mg comprimidos, 1 comprimido cada 12 horas si tolerancia y función renal adecuadas"
    ],
    "allergies": [
      {
        "description": "Alergia a metoclopramida: distonía aguda",
        "code": "ALG-SINT-004"
      }
    ],
    "followUpRecommendations": "Revisión en consulta de Endocrinología en 7 días con registro de glucemias. Analítica con HbA1c y perfil lipídico en 3 meses. Contacto con enfermería educadora en 48 horas."
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con `Location`; `reportDateTime` en UTC (`2025-08-09T16:15:00Z`).

### Bundle (mapper actual)

- `Bundle.type = transaction`; `timestamp = 2025-08-09T16:15:00Z`; **13 entradas**.
- Orden: `Composition`, `Patient`, `Organization`, `Practitioner`, `Encounter`, `Condition`,
  `Procedure` ×2, `AllergyIntolerance`, `MedicationStatement` ×4.
- `Patient`: `Diego Herrera Paz`, `male`, `1980-03-11`; `identifier[0]` es el pasaporte
  `SINT-P-000045` con `type.text = "PASAPORTE"` y `identifier[1]` `AUT-SINT-3004`. El
  `request.url` del `Patient` usa el `identifier` del documento:
  `PUT Patient?identifier=https://healthsem.example/fhir/sid/document-type|SINT-P-000045`.
- `Organization`: `Hospital Sintético C`, `CIAS-SINT-C`, contacto en Málaga.
- `Practitioner`: `Dr. Samuel Ortega Ledesma`, `COL-SINT-3004`, servicio `Endocrinología y
  Nutrición`.
- `Encounter`: `class = EMER`, motivo de ingreso, servicio y `actualPeriod.end`.
- `Condition`: CIE-10 `E10.1` con descripción en `display` y `text`.
- `Procedure` ×2: fluidoterapia/perfusión de insulina y gasometría arterial seriada.
- `AllergyIntolerance`: metoclopramida, `ALG-SINT-004`, `recordedDate` = fecha del informe.
- `MedicationStatement` ×4: insulina glargina, insulina lispro pautada, insulina lispro de
  rescate y metformina; todas con `status = recorded` y `dateAsserted`.
- `Composition` con **11 secciones**; la sección "Resultados de laboratorio" conserva
  literalmente pH `7,18`, bicarbonato `9 mmol/L`, anion gap `24 mmol/L`, cetonemia `4,2 mmol/L`
  y HbA1c `9,8 %`.

### Brecha / comportamiento deseable

- Gasometría, iones, cetonemia y HbA1c no se convierten en `Observation`; el riesgo de no poder
  interpretar valores críticos de forma automatizada es relevante.
- Las insulinas y la metformina se registran como texto libre en `MedicationStatement`, sin
  codificación de medicamento ni dosis estructurada.

## 5. Errores y avisos

- **Errores esperados:** ninguno.
- **Avisos esperados:** ninguno con la API actual. Deseable (no implementado): aviso por
  ausencia de `Observation` para valores críticos de gasometría y por medicación no codificada.

## 6. Criterio de aceptación

- [ ] `201 Created` y Bundle `transaction` con 13 entradas.
- [ ] Patient con pasaporte como primer `identifier`, `type.text = PASAPORTE`, y segundo
      identificador autonómico; URL de `PUT` condicional coherente.
- [ ] `Condition.code` CIE-10 `E10.1`; dos `Procedure`; una alergia; cuatro
      `MedicationStatement`.
- [ ] Once secciones con el texto completo de la gasometría y las unidades.
- [ ] Evaluación de brecha: falla si se exige estructura de `Observation` para los valores
      críticos.

## 7. Riesgo clínico

**Medio.** La pauta de insulina, la evolución y las recomendaciones de alarma están íntegras y
son legibles. La ausencia de observaciones estructuradas impide alertas automáticas sobre valores
críticos (pH, potasio, bicarbonato) y la medicación sin código limita la conciliación
automatizada.
