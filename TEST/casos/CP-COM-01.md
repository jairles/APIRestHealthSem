# CP-COM-01 — Neumonía adquirida en la comunidad en paciente anciana

| Campo | Valor |
|---|---|
| **ID** | CP-COM-01 |
| **Categoría** | A. Datos completos (CP-COM) |
| **Hospital de origen** | Hospital Sintético A (`CIAS-SINT-A`) |
| **Aspectos evaluados** | 1 · Transformación FHIR R5; 2 · Significado clínico; 3 · Validación estructural; 5 · Utilidad de la interfaz |
| **Veredicto esperado con la API actual** | Aceptado — `201 Created` |
| **Riesgo clínico si se pierde el significado** | **Medio** |

## 1. Descripción y objetivo de la prueba

Informe de alta de una mujer de 72 años con neumonía adquirida en la comunidad que ingresa por
urgencias y evoluciona favorablemente con levofloxacino. El caso rellena **todos** los campos
del contrato, incluidas la dirección y los contactos del centro y de la paciente, la analítica
completa con unidades y rangos, la imagen, el ECG, la evolución, el tratamiento, las
recomendaciones y el seguimiento.

Objetivo: comprobar que un informe completo se transforma en un Bundle `transaction` válido con
todos los recursos esperados, conserva íntegros los valores numéricos y unidades en la narrativa
de la `Composition` y ofrece al cliente una respuesta clara (`201 Created` + `Location`).

## 2. Datos sintéticos y códigos

- Datos personales, direcciones, teléfonos y correos **inventados** (correo en dominio `.test`/`.example`).
- Diagnóstico: **CIE-10 real `J18.9`** (*Neumonía adquirida en la comunidad, no especificada*).
- Alergia: código **inventado a propósito `ALG-SINT-001`** (sistema local de alergias; no es un código clínico estándar).
- No se usan códigos de procedimiento.

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-COM-01.json`](../entradas/CP-COM-01.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-11-04T11:20:00+01:00",
    "responsibleProfessionalId": "COL-SINT-1001",
    "responsibleProfessionalName": "Dra. Irene Salas Moreno",
    "responsibleService": "Neumología"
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
    "firstName": "Lucía",
    "firstSurname": "Fuentes",
    "secondSurname": "Aranda",
    "birthDate": "1954-02-18",
    "sexCode": "F",
    "documentType": "DNI",
    "documentNumber": "00000000T",
    "autonomicId": "AUT-SINT-1001",
    "address": {
      "roadType": "Calle",
      "roadName": "de los Olmos",
      "buildingNumber": "14",
      "postalCode": "28003",
      "municipality": "Madrid",
      "province": "Madrid",
      "country": "ES"
    },
    "phone": "+34600000001",
    "email": "lucia.fuentes@example.test"
  },
  "careProcess": {
    "dischargeReason": "Mejoría clínica con estabilidad respiratoria, tolerancia oral y resolución parcial de la fiebre.",
    "admissionReason": "Disnea progresiva de 48 horas, fiebre de hasta 38,9 °C y tos productiva con expectoración verdosa.",
    "admissionType": "URGENTE",
    "physicalExaminationSummary": "Consciente y orientada. TA 128/76 mmHg, FC 96 lpm, FR 22 rpm, T 38,2 °C, SatO2 92 % con FiO2 0,21. Auscultación pulmonar con crepitantes en base derecha. Sin edemas periféricos ni signos de insuficiencia cardíaca.",
    "laboratoryResultsSummary": "Leucocitos 15.200/µL con neutrofilia 86 %; PCR 85 mg/L; procalcitonina 0,8 ng/mL; creatinina 1,1 mg/dL; urea 38 mg/dL; sodio 136 mmol/L; potasio 4,1 mmol/L. Gasometría arterial: pH 7,44, PaO2 62 mmHg, PaCO2 34 mmHg, bicarbonato 23 mmol/L.",
    "imagingResultsSummary": "Radiografía de tórax: condensación alveolar con broncograma aéreo en lóbulo inferior derecho. TC torácica sin derrame pleural significativo.",
    "otherTestsSummary": "ECG en ritmo sinusal a 95 lpm sin alteraciones agudas. Hemocultivos extraídos al ingreso.",
    "clinicalEvolution": "Ingreso en Neumología. Se inició antibioterapia empírica con levofloxacino y soporte con oxigenoterapia de bajo flujo. Mejoría progresiva de la disnea y del intercambio gaseoso; afebril desde el segundo día. Alta al quinto día con SatO2 95 % respirando aire ambiente.",
    "primaryDiagnosisDescription": "Neumonía adquirida en la comunidad, no especificada",
    "primaryDiagnosisCode": "J18.9",
    "procedures": [
      {
        "description": "Radiografía de tórax al ingreso y de control"
      },
      {
        "description": "Punción arterial para gasometría"
      }
    ],
    "dischargeTreatment": "Levofloxacino 500 mg comprimidos, 1 comprimido cada 24 horas durante 5 días. Paracetamol 1 g cada 8 horas si fiebre o dolor. Salbutamol inhalador 100 µg a demanda si disnea.",
    "generalRecommendations": "Hidratación oral abundante, reposo relativo, abstención tabáquica y control de temperatura. Acudir a urgencias si fiebre persistente, disnea de reposo o dolor torácico.",
    "dischargeMedications": [
      "Levofloxacino 500 mg comprimidos, 1 comprimido cada 24 horas durante 5 días",
      "Paracetamol 1 g comprimidos, 1 comprimido cada 8 horas si fiebre o dolor",
      "Salbutamol 100 µg/inhalación, 1-2 inhalaciones a demanda si disnea"
    ],
    "allergies": [
      {
        "description": "Alergia a penicilina: exantema cutáneo leve",
        "code": "ALG-SINT-001"
      }
    ],
    "followUpRecommendations": "Revisión por su médico de atención primaria en 7 días. Radiografía de tórax de control en 4-6 semanas."
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con cabecera `Location: /api/v1/discharge-reports/{id}`.
- Cuerpo con el informe creado (`id`, `document`, `issuingInstitution`, `patient`, `careProcess`,
  `createdAt`, `updatedAt`); `document.reportDateTime` normalizado a UTC
  (`2025-11-04T10:20:00Z`).

### Bundle (mapper actual)

- `Bundle.type = transaction`, `Bundle.id` = id del informe, `identifier` =
  `https://healthsem.example/fhir/sid/discharge-report|{id}`, `timestamp` =
  `2025-11-04T10:20:00Z`.
- **12 entradas** en este orden (la `Composition` se inserta al principio):

| # | Recurso | `request.method` / `request.url` |
|---|---|---|
| 0 | `Composition` | `POST Composition` |
| 1 | `Patient` | `PUT Patient?identifier=https://healthsem.example/fhir/sid/document-type\|00000000T` |
| 2 | `Organization` | `PUT Organization?identifier=https://healthsem.example/fhir/sid/cias\|CIAS-SINT-A` |
| 3 | `Practitioner` | `PUT Practitioner?identifier=https://healthsem.example/fhir/sid/professional-id\|COL-SINT-1001` |
| 4 | `Encounter` | `POST Encounter` |
| 5 | `Condition` | `POST Condition` |
| 6–7 | `Procedure` ×2 | `POST Procedure` (fullUrl con índice 0 y 1) |
| 8 | `AllergyIntolerance` | `POST AllergyIntolerance` |
| 9–11 | `MedicationStatement` ×3 | `POST MedicationStatement` (índices 0, 1, 2) |

- Todos los `fullUrl` son `urn:uuid:` deterministas derivados del `id` del informe y del tipo de
  recurso (y del índice en recursos repetibles).
- **Patient**: `identifier[0]` DNI `00000000T` con `type.text = "DNI"`; `identifier[1]`
  `AUT-SINT-1001` (sistema autonómico); nombre oficial `Lucía Fuentes Aranda` (family
  `Fuentes Aranda`, given `Lucía`); `gender = female`; `birthDate = 1954-02-18`; dirección HOME
  (`line = "Calle de los Olmos 14"`, `postalCode = 28003`, `city = Madrid`, `state = Madrid`,
  `country = ES`); `telecom` teléfono `+34600000001` y correo `lucia.fuentes@example.test`.
- **Organization**: `identifier` `CIAS-SINT-A`; `name = "Hospital Sintético A"`; `contact[0]`
  con dirección `Calle de la Salud 10`, `28001`, Madrid y `telecom` de teléfono y correo.
- **Practitioner**: `identifier` `COL-SINT-1001` (sistema de colegiado);
  `name[0].use = official`, `name[0].text = "Dra. Irene Salas Moreno"`.
- **Encounter**: `status = completed`; `class` = `EMER` (`emergency`) porque `admissionType`
  contiene `URG`; `participant.actor` → Practitioner; `serviceType` con texto `Neumología`;
  `reason` con el motivo de ingreso; `actualPeriod.end` = fecha del informe; `subject` →
  Patient y `serviceProvider` → Organization.
- **Condition**: `clinicalStatus` `active`; `verificationStatus` `confirmed`; `code.coding` =
  `{system: http://hl7.org/fhir/sid/icd-10, code: J18.9, display: "Neumonía adquirida en la
  comunidad, no especificada"}`, con `text` igual a la descripción; `subject` y `encounter`.
- **Procedure ×2**: `status = completed`; `code.text` = cada descripción; sin `coding` porque no
  se informa código; `subject` y `encounter`.
- **AllergyIntolerance**: `clinicalStatus = active`; `code` con `text` "Alergia a penicilina:
  exantema cutáneo leve" y `coding` `{system: https://healthsem.example/fhir/sid/allergy-code,
  code: ALG-SINT-001, display: <misma descripción>}`; `patient` → Patient; `encounter`;
  `recordedDate` = fecha del informe.
- **MedicationStatement ×3**: `status = recorded`; `medication.concept.text` = cada línea de
  `dischargeMedications`; `subject`; `encounter`; `dateAsserted` = fecha del informe.
- **Composition**: `status = final`; `type` = LOINC `18842-5` (*Discharge summary*); `date` =
  fecha del informe; `title = "Informe de alta hospitalaria"`; `subject` → Patient; `author` →
  Practitioner; `custodian` → Organization; `encounter` → Encounter.
- **11 secciones** narrativas, todas presentes y en el orden fijo del mapper:
  1. Motivo de ingreso · 2. Motivo de alta · 3. Diagnóstico principal · 4. Exploración física ·
  5. Resultados de laboratorio · 6. Resultados de imagen · 7. Otras pruebas · 8. Evolución
  clínica · 9. Tratamiento al alta · 10. Recomendaciones generales · 11. Seguimiento.
  Cada `section.text` es un `Narrative` `generated` con `<div xmlns="http://www.w3.org/1999/xhtml"><p>…</p></div>`
  y el texto íntegro de la entrada (los caracteres `&`, `<`, `>` se escapan como `&amp;`,
  `&lt;`, `&gt;`).

### Brecha / comportamiento deseable

- Constantes, analítica, gasometría y ECG quedan **solo como texto narrativo**; no se generan
  `Observation` ni `DiagnosticReport`, y las unidades (`mg/dL`, `mmHg`, `mmol/L`, `%`) no son
  estructuradas ni consultables. Es una carencia del contrato actual, no un error de este caso.
- La alergia se codifica con un sistema local; no se dispone de un sistema clínico estándar.

## 5. Errores y avisos

- **Errores esperados:** ninguno.
- **Avisos esperados:** ninguno con la API actual. Deseable (no implementado): advertir que las
  observaciones con unidades solo se conservan como texto y no como `Observation`.

## 6. Criterio de aceptación

- [ ] El API responde `201 Created` con `Location` válido.
- [ ] El Bundle es `transaction`, contiene 12 entradas y la primera es `Composition`.
- [ ] Patient, Organization y Practitioner usan `PUT` condicional con el `identifier` correcto;
      el resto usa `POST` con el tipo de recurso como URL.
- [ ] `Encounter.class` contiene `EMER` y `Condition.code` usa CIE-10 `J18.9` con la descripción
      como `display`.
- [ ] Existen 11 secciones de `Composition` con los títulos y textos esperados; los valores con
      unidades se conservan literalmente.
- [ ] Se generan 2 `Procedure`, 1 `AllergyIntolerance` con `recordedDate` y 3
      `MedicationStatement` con `dateAsserted`.
- [ ] Evaluación de brecha: si se exige FHIR estructurado para las observaciones, el caso
      **falla** por ausencia de `Observation` (limitación conocida del contrato).

## 7. Riesgo clínico

**Medio.** El contenido clínico esencial (diagnóstico, tratamiento, alergia y evolución) está
presente y es legible en la narrativa, por lo que otra persona puede reconstruir el episodio. Sin
embargo, la pérdida de estructura en constantes y analítica impide comparar valores, aplicar
rangos de referencia o reutilizar los datos en decisiones automatizadas; un error de transcripción
en el texto libre pasaría desapercibido.
