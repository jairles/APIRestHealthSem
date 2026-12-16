# CP-HOS-05 — Hospital C: neumonía en inglés con códigos locales

| Campo | Valor |
|---|---|
| **ID** | CP-HOS-05 |
| **Categoría** | C. Orígenes diferentes (CP-HOS) |
| **Hospital de origen** | Hospital Sintético C (`CIAS-SINT-C`) |
| **Aspectos evaluados** | 1 · Transformación FHIR R5; 2 · Significado clínico; 3 · Validación estructural; 4 · Identificación de errores |
| **Veredicto esperado con la API actual** | Aceptado — `201 Created` (brecha: códigos locales etiquetados como CIE-10) |
| **Riesgo clínico si se pierde el significado** | **Medio** |

## 1. Descripción y objetivo de la prueba

Varón de 47 años con neumonía adquirida en la comunidad atendido en el Hospital C. El informe
está en inglés, con el texto clínico libre habitual, y el centro identifica diagnóstico,
procedimiento y alergia con **códigos locales propios** que no pertenecen a ninguna terminología
estándar:

- Diagnóstico: `HOSP-C-DX-042` (*Community-acquired pneumonia*).
- Procedimiento: `HOSP-C-PROC-007` (*Chest X-ray*).
- Alergia: `HOSP-C-ALG-003` (*Shellfish allergy: urticaria*).

El resto del informe está completo (constantes, analítica breve, imagen, ECG, evolución,
tratamiento, recomendaciones y seguimiento).

Objetivo: evaluar cómo trata la API un origen que usa su propio catálogo local. El mapper
etiqueta los códigos de diagnóstico y procedimiento como CIE-10 y los de alergia con el sistema
local de HealthSem; este caso evidencia que no existe forma de declarar un sistema local ni de
avisar de que el código no es CIE-10, con el consiguiente riesgo de interpretación errónea.

## 2. Datos sintéticos y códigos

- Identidad, domicilio, contactos, centro y profesional **inventados**; pasaporte sintético
  `SYN-P-000047`.
- Códigos **inventados a propósito** (catálogo local ficticio del Hospital C):
  `HOSP-C-DX-042`, `HOSP-C-PROC-007` y `HOSP-C-ALG-003`.
- Textos clínicos en inglés.

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-HOS-05.json`](../entradas/CP-HOS-05.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-03-27T12:05:00+01:00",
    "responsibleProfessionalId": "COL-SINT-3017",
    "responsibleProfessionalName": "Dr. Peter L. Hartman",
    "responsibleService": "Internal Medicine"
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
    "firstName": "Robert",
    "firstSurname": "Ellison",
    "secondSurname": "Marsh",
    "birthDate": "1978-02-19",
    "sexCode": "M",
    "documentType": "PASAPORTE",
    "documentNumber": "SYN-P-000047",
    "autonomicId": "AUT-SINT-3017",
    "address": {
      "roadType": "Calle",
      "roadName": "del Puerto",
      "buildingNumber": "5",
      "postalCode": "29001",
      "municipality": "Málaga",
      "province": "Málaga",
      "country": "ES"
    },
    "phone": "+34600000013",
    "email": "robert.marsh@example.test"
  },
  "careProcess": {
    "dischargeReason": "Afebrile, improved dyspnea and oral intake tolerated.",
    "admissionReason": "Fever, dyspnea and productive cough for 4 days.",
    "admissionType": "HOSPITALIZATION",
    "physicalExaminationSummary": "BP 124/76 mmHg, HR 88 bpm, RR 20 rpm, T 37.5 °C, SpO2 94 % on room air. Crackles at the right lung base.",
    "laboratoryResultsSummary": "White cell count 12,400/µL, CRP 64 mg/L, creatinine 1.0 mg/dL.",
    "imagingResultsSummary": "Chest X-ray: right lower lobe consolidation.",
    "otherTestsSummary": "ECG sinus rhythm without acute changes.",
    "clinicalEvolution": "Admitted with community-acquired pneumonia. Treated with ceftriaxone and azithromycin for 3 days, then oral amoxicillin/clavulanate. Clinical improvement. Discharged on day 5.",
    "primaryDiagnosisDescription": "Community-acquired pneumonia",
    "primaryDiagnosisCode": "HOSP-C-DX-042",
    "procedures": [
      {
        "description": "Chest X-ray",
        "code": "HOSP-C-PROC-007"
      }
    ],
    "dischargeTreatment": "Amoxicillin/clavulanic acid 875/125 mg tablets every 12 hours for 5 days. Paracetamol 1 g every 8 hours if needed.",
    "generalRecommendations": "Complete antibiotic course, maintain hydration and avoid smoking. Seek urgent care if fever persists, worsening dyspnea or chest pain.",
    "dischargeMedications": [
      "Amoxicillin/clavulanic acid 875/125 mg tablets, 1 tablet every 12 hours for 5 days",
      "Paracetamol 1 g tablets, 1 tablet every 8 hours if needed"
    ],
    "allergies": [
      {
        "description": "Shellfish allergy: urticaria",
        "code": "HOSP-C-ALG-003"
      }
    ],
    "followUpRecommendations": "Review with primary care physician in 7 days; repeat chest X-ray in 6 weeks."
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con `Location`; `reportDateTime` en UTC (`2025-03-27T11:05:00Z`).

### Bundle (mapper actual)

- `Bundle.type = transaction`; `timestamp = 2025-03-27T11:05:00Z`; **10 entradas**:
  `Composition`, `Patient`, `Organization`, `Practitioner`, `Encounter`, `Condition`,
  `Procedure`, `AllergyIntolerance`, `MedicationStatement` ×2.
- `Patient`: `Robert Ellison Marsh`, `male`, `1978-02-19`, pasaporte `SYN-P-000047`,
  `AUT-SINT-3017`, dirección y contactos.
- `Encounter`: `class = IMP` porque `admissionType = HOSPITALIZATION` contiene `HOSP`;
  servicio `Internal Medicine`; motivo de ingreso; `actualPeriod.end`.
- `Condition`: `code = { text: "Community-acquired pneumonia", coding: [{ system:
  "http://hl7.org/fhir/sid/icd-10", code: "HOSP-C-DX-042", display: "Community-acquired
  pneumonia" }] }` — **sistema incorrecto** para un código local.
- `Procedure`: `code` con `code = "HOSP-C-PROC-007"`, `display = "Chest X-ray"`, `system =
  "http://hl7.org/fhir/sid/icd-10"` — **sistema incorrecto**.
- `AllergyIntolerance`: `code` con `code = "HOSP-C-ALG-003"`, `display = "Shellfish allergy:
  urticaria"`, `system = "https://healthsem.example/fhir/sid/allergy-code"` — tampoco es el
  sistema local del hospital. `recordedDate` = fecha del informe.
- `MedicationStatement` ×2: amoxicilina/clavulánico y paracetamol.
- `Composition`: **11 secciones** con el texto en inglés conservado.

### Brecha / comportamiento deseable

- Lo deseable sería que la entrada permitiera declarar el sistema de cada código (por ejemplo,
  una URI local `https://hospital-sintetico-c.example/fhir/CodeSystem/diagnostico`) y que la
  salida conservara `Condition.code.coding.system`, `Procedure.code.coding.system` y
  `AllergyIntolerance.code.coding.system` con esa URI.
- Alternativamente, si no se informa sistema, debería emitirse un aviso de que el código tiene
  formato no estándar / no verificable contra CIE-10 antes de etiquetarlo como CIE-10.

## 5. Errores y avisos

- **Errores esperados:** ninguno (el informe cumple el contrato).
- **Avisos esperados (no implementados):** código con formato no reconocible como CIE-10/sistema
  local; pérdida del sistema de codificación de origen.
- **Resultado actual:** `201` con los tres códigos bajo sistemas que no son los suyos → brecha
  semántica.

## 6. Criterio de aceptación

- [ ] `201 Created`; Bundle `transaction` con 10 entradas.
- [ ] `Encounter.class` contiene `IMP` (`HOSPITALIZATION`).
- [ ] Textos en inglés conservados en las 11 secciones.
- [ ] **Criterio de corrección semántica (hoy falla):** los códigos locales deben conservar su
      sistema de origen o acompañarse de un aviso; no deben declararse como CIE-10 sin
      verificación.
- [ ] Si se mantiene el comportamiento actual, se registra como brecha de riesgo medio.

## 7. Riesgo clínico

**Medio.** El diagnóstico y el procedimiento se entienden por el texto en inglés y el tratamiento
es legible. El riesgo aparece al integrar el Bundle: un `Condition` con un código local
disfrazado de CIE-10 puede confundir a sistemas de explotación o de validación terminológica y
hacer que el episodio no sea localizable por los códigos estándar.
