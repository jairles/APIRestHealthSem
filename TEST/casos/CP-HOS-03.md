# CP-HOS-03 — Hospital C: apendicitis en inglés con códigos SNOMED CT

| Campo | Valor |
|---|---|
| **ID** | CP-HOS-03 |
| **Categoría** | C. Orígenes diferentes (CP-HOS) |
| **Hospital de origen** | Hospital Sintético C (`CIAS-SINT-C`) |
| **Aspectos evaluados** | 1 · Transformación FHIR R5; 2 · Significado clínico; 4 · Identificación de errores |
| **Veredicto esperado con la API actual** | Aceptado técnicamente (`201 Created`) pero **fallo de conservación del significado** (brecha) |
| **Riesgo clínico si se pierde el significado** | **Alto** |

## 1. Descripción y objetivo de la prueba

Mujer de 56 años con apendicitis aguda intervenida mediante apendicectomía laparoscópica en el
Hospital C. El informe se redacta íntegramente en **inglés** y el centro utiliza **SNOMED CT**
para diagnóstico y procedimiento:

- Diagnóstico: `74400008` (*Acute appendicitis*).
- Procedimiento: `80146002` (*Appendectomy*).

El resto del informe está completo (exploración, laboratorio, ecografía, ECG, evolución
postoperatoria, tres medicamentos al alta, alergia al látex y seguimiento).

Objetivo: evaluar si la transformación conserva el **sistema de codificación** de un origen que
no usa CIE-10. El mapper actual asigna siempre CIE-10 a diagnóstico y procedimientos; este caso
debe evidenciar que los códigos SNOMED CT quedarían etiquetados bajo el sistema equivocado, lo
que es una corrupción semántica aunque el Bundle sea sintácticamente válido.

## 2. Datos sintéticos y códigos

- Identidad, domicilio, contactos, centro y profesional **inventados**; pasaporte sintético
  `SYN-P-000056`.
- Diagnóstico: **SNOMED CT real `74400008`** (*Acute appendicitis*); procedimiento: **SNOMED CT
  real `80146002`** (*Appendectomy*).
- Alergia: **código inventado a propósito `ALG-SINT-016`** (sistema local de alergias).
- Los textos clínicos están en inglés (la ficha va en español).

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-HOS-03.json`](../entradas/CP-HOS-03.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-06-30T16:00:00+02:00",
    "responsibleProfessionalId": "COL-SINT-3016",
    "responsibleProfessionalName": "Dr. Peter L. Hartman",
    "responsibleService": "General Surgery"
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
    "firstName": "Margaret",
    "firstSurname": "Ellery",
    "secondSurname": "Dawson",
    "birthDate": "1969-08-17",
    "sexCode": "F",
    "documentType": "PASAPORTE",
    "documentNumber": "SYN-P-000056",
    "autonomicId": "AUT-SINT-3016",
    "address": {
      "roadType": "Calle",
      "roadName": "del Puerto",
      "buildingNumber": "5",
      "postalCode": "29001",
      "municipality": "Málaga",
      "province": "Málaga",
      "country": "ES"
    },
    "phone": "+34600000011",
    "email": "margaret.dawson@example.test"
  },
  "careProcess": {
    "dischargeReason": "Afebrile, tolerating oral intake, controlled pain and clean laparoscopic wounds.",
    "admissionReason": "Right lower quadrant abdominal pain, anorexia and low-grade fever for 18 hours.",
    "admissionType": "URGENT",
    "physicalExaminationSummary": "BP 126/78 mmHg, HR 94 bpm, RR 18 rpm, T 37.9 °C, SpO2 98 %. Tenderness and rebound in the right lower quadrant at McBurney's point. No generalized guarding.",
    "laboratoryResultsSummary": "WBC 15,600/µL with 88 % neutrophils; CRP 68 mg/L; creatinine 0.9 mg/dL; bilirubin and liver enzymes within normal limits.",
    "imagingResultsSummary": "Abdominal ultrasound: non-compressible tubular structure 9 mm in diameter in the right lower quadrant with surrounding fat stranding. No free fluid.",
    "otherTestsSummary": "ECG sinus rhythm at 92 bpm. Urinalysis without signs of infection.",
    "clinicalEvolution": "Admitted for suspected acute appendicitis. Laparoscopic appendectomy performed without complications; histopathology confirmed acute phlegmonous appendicitis. Uneventful postoperative course. Discharged on postoperative day 2.",
    "primaryDiagnosisDescription": "Acute appendicitis",
    "primaryDiagnosisCode": "74400008",
    "procedures": [
      {
        "description": "Laparoscopic appendectomy",
        "code": "80146002"
      }
    ],
    "dischargeTreatment": "Amoxicillin/clavulanic acid 875/125 mg tablets every 12 hours for 5 days. Paracetamol 1 g every 8 hours as needed for pain. Ibuprofen 400 mg every 8 hours with food if needed.",
    "generalRecommendations": "Return to normal diet gradually. Avoid heavy lifting for 2 weeks. Keep wounds clean and dry. Seek urgent care for fever, increasing pain, vomiting or wound discharge.",
    "dischargeMedications": [
      "Amoxicillin/clavulanic acid 875/125 mg tablets, 1 tablet every 12 hours for 5 days",
      "Paracetamol 1 g tablets, 1 tablet every 8 hours as needed for pain",
      "Ibuprofen 400 mg tablets, 1 tablet every 8 hours with food if needed"
    ],
    "allergies": [
      {
        "description": "Allergy to latex: contact dermatitis",
        "code": "ALG-SINT-016"
      }
    ],
    "followUpRecommendations": "Review in General Surgery clinic in 10 days for wound check and histopathology results. GP review in 1 week."
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con `Location`; `reportDateTime` en UTC (`2025-06-30T14:00:00Z`).

### Bundle (mapper actual)

- `Bundle.type = transaction`; `timestamp = 2025-06-30T14:00:00Z`; **11 entradas**:
  `Composition`, `Patient`, `Organization`, `Practitioner`, `Encounter`, `Condition`,
  `Procedure`, `AllergyIntolerance`, `MedicationStatement` ×3.
- `Patient`: `Margaret Ellery Dawson`, `female`, `1969-08-17`, pasaporte `SYN-P-000056`,
  `AUT-SINT-3016`, dirección y contactos.
- `Encounter`: `class = EMER` (`admissionType = URGENT`), servicio `General Surgery`, motivo de
  ingreso en inglés y `actualPeriod.end`.
- `Condition`: `code = { text: "Acute appendicitis", coding: [{ system:
  "http://hl7.org/fhir/sid/icd-10", code: "74400008", display: "Acute appendicitis" }] }` —
  **sistema incorrecto** para un código SNOMED CT.
- `Procedure`: `code = { text: "Laparoscopic appendectomy", coding: [{ system:
  "http://hl7.org/fhir/sid/icd-10", code: "80146002", display: "Laparoscopic appendectomy" }] }`
  — **sistema incorrecto**.
- `AllergyIntolerance`: `Allergy to latex: contact dermatitis`, `ALG-SINT-016` en sistema local
  de alergias, `recordedDate` = fecha del informe.
- `MedicationStatement` ×3: amoxicilina/clavulánico, paracetamol e ibuprofeno.
- `Composition`: **11 secciones** con los textos en inglés íntegros (sin etiqueta de idioma
  `language`).

### Brecha / comportamiento deseable

- Lo correcto sería `Condition.code.coding.system = http://snomed.info/sct` y
  `Procedure.code.coding.system = http://snomed.info/sct` (o un campo de sistema en la entrada
  que permita declararlo). El contrato actual no tiene forma de indicar el sistema de
  codificación.
- Sin detección, el servidor FHIR recibiría un código SNOMED CT declarado como CIE-10: un
  consumidor que filtre por CIE-10 obtendría resultados falsos y uno que valide el código contra
  CIE-10 lo rechazaría.
- No hay etiqueta `language` que preserve el idioma del informe.

## 5. Errores y avisos

- **Errores esperados:** ninguno sintáctico (el JSON es válido y cumple las reglas del contrato).
- **Avisos esperados (no implementados):** debería advertirse o rechazarse que el código no
  corresponde al sistema CIE-10 declarado (o exigir declarar el sistema).
- **Resultado actual:** `201` con sistemas de codificación erróneos → **fallo de significado**
  aunque el caso pase la validación estructural.

## 6. Criterio de aceptación

- [ ] `201 Created`; Bundle `transaction` con 11 entradas.
- [ ] Los textos en inglés se conservan íntegros en las 11 secciones.
- [ ] **Criterio de corrección semántica (hoy falla):** `Condition.code.coding.system` debe ser
      `http://snomed.info/sct` para `74400008` y `Procedure.code.coding.system` debe ser
      `http://snomed.info/sct` para `80146002`.
- [ ] Si se mantiene el comportamiento actual, el caso se registra como **brecha de riesgo alto**
      y no debe presentarse como transformación correcta.

## 7. Riesgo clínico

**Alto.** Aunque el texto "Acute appendicitis" sigue presente, el código clínico queda asociado a
una terminología que no le corresponde. Un sistema receptor que confíe en el código y en su
sistema puede clasificar mal el episodio, rechazar el recurso o cruzarlo con catálogos
incorrectos; la etiqueta errónea es difícil de detectar una vez integrada. Es un fallo silencioso
de interoperabilidad.
