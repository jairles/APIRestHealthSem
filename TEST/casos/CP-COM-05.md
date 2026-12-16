# CP-COM-05 — Fractura del cuello del fémur en paciente anciana frágil

| Campo | Valor |
|---|---|
| **ID** | CP-COM-05 |
| **Categoría** | A. Datos completos (CP-COM) |
| **Hospital de origen** | Hospital Sintético A (`CIAS-SINT-A`) |
| **Aspectos evaluados** | 1 · Transformación FHIR R5; 2 · Significado clínico; 3 · Validación estructural; 5 · Utilidad de la interfaz |
| **Veredicto esperado con la API actual** | Aceptado — `201 Created` |
| **Riesgo clínico si se pierde el significado** | **Medio** |

## 1. Descripción y objetivo de la prueba

Mujer de 86 años con fractura desplazada del cuello femoral izquierdo tras una caída, tratada
mediante artroplastia parcial de cadera y alta con profilaxis tromboembólica prolongada,
analgesia multimodal, calcio/vitamina D, prevención de caídas y fisioterapia.

Objetivo: evaluar un informe geriátrico-traumatológico completo que incluye fragilidad,
valoración preanestésica, polifarmacia y recomendaciones de seguridad; comprobar que las fechas
de tratamiento prolongado (`28 días`), la alergia/intolerancia a codeína y la medicación al alta
se conservan y que el cliente recibe una respuesta utilizable.

## 2. Datos sintéticos y códigos

- Identidad, domicilio, teléfonos y correos **inventados**.
- Diagnóstico: **CIE-10 real `S72.0`** (*Fractura del cuello del fémur*).
- Alergia/intolerancia: **código inventado a propósito `ALG-SINT-005`**.
- Procedimientos solo como descripción.

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-COM-05.json`](../entradas/CP-COM-05.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-12-02T08:30:00+01:00",
    "responsibleProfessionalId": "COL-SINT-1005",
    "responsibleProfessionalName": "Dr. Álvaro Nieto Sanz",
    "responsibleService": "Traumatología y Cirugía Ortopédica"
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
    "firstName": "Josefa",
    "firstSurname": "Delgado",
    "secondSurname": "Ramos",
    "birthDate": "1939-01-30",
    "sexCode": "F",
    "documentType": "DNI",
    "documentNumber": "00000003A",
    "autonomicId": "AUT-SINT-1005",
    "address": {
      "roadType": "Calle",
      "roadName": "de la Encina",
      "buildingNumber": "3",
      "postalCode": "28005",
      "municipality": "Madrid",
      "province": "Madrid",
      "country": "ES"
    },
    "phone": "+34600000005",
    "email": "josefa.delgado@example.test"
  },
  "careProcess": {
    "dischargeReason": "Postoperatorio favorable, herida quirúrgica limpia, control del dolor adecuado y deambulación asistida con andador.",
    "admissionReason": "Caída fortuita en el domicilio con dolor intenso en cadera izquierda e incapacidad para la deambulación.",
    "admissionType": "URGENTE",
    "physicalExaminationSummary": "TA 138/74 mmHg, FC 78 lpm, T 36,5 °C, SatO2 96 %. Miembro inferior izquierdo acortado y en rotación externa, dolor a la palpación en cadera izquierda. Sin focalidad neurológica. Piel íntegra. Fragilidad visual y auditiva moderadas.",
    "laboratoryResultsSummary": "Hemoglobina 10,8 g/dL; hematocrito 32 %; leucocitos 7.900/µL; plaquetas 210.000/µL; INR 1,1; creatinina 0,9 mg/dL; urea 42 mg/dL; sodio 138 mmol/L; potasio 4,2 mmol/L; glucosa 98 mg/dL.",
    "imagingResultsSummary": "Radiografía de cadera izquierda: fractura desplazada del cuello femoral (Garden III). Radiografía de tórax: sin infiltrados agudos. ECG sin alteraciones significativas.",
    "otherTestsSummary": "Valoración preanestésica ASA III. Ecocardiograma transtorácico con FEVI 55 % y estenosis aórtica leve.",
    "clinicalEvolution": "Ingreso en Traumatología. Se realizó artroplastia parcial de cadera izquierda bajo anestesia raquídea sin complicaciones. Profilaxis tromboembólica con enoxaparina y analgesia multimodal. Inicio de sedestación y deambulación asistida con fisioterapia desde el primer día postoperatorio. Sin delirium ni complicaciones infecciosas. Alta al quinto día.",
    "primaryDiagnosisDescription": "Fractura del cuello del fémur izquierdo",
    "primaryDiagnosisCode": "S72.0",
    "procedures": [
      {
        "description": "Artroplastia parcial de cadera izquierda"
      },
      {
        "description": "Radiografía de cadera izquierda urgente"
      }
    ],
    "dischargeTreatment": "Enoxaparina 40 mg subcutánea cada 24 horas durante 28 días. Paracetamol 1 g comprimidos cada 8 horas. Tramadol 50 mg comprimidos si dolor moderado-intenso cada 8 horas. Calcio/vitamina D3 500 mg/800 UI cada 12 horas.",
    "generalRecommendations": "Deambulación asistida con andador y fisioterapia domiciliaria. Prevención de caídas en el domicilio. Cuidado de la herida quirúrgica. Acudir a urgencias si fiebre, dolor incontrolable, supuración de la herida o signos de trombosis.",
    "dischargeMedications": [
      "Enoxaparina 40 mg inyectable subcutáneo, 1 dosis cada 24 horas durante 28 días",
      "Paracetamol 1 g comprimidos, 1 comprimido cada 8 horas",
      "Tramadol 50 mg comprimidos, 1 comprimido cada 8 horas si dolor moderado-intenso",
      "Calcio/vitamina D3 500 mg/800 UI comprimidos, 1 comprimido cada 12 horas"
    ],
    "allergies": [
      {
        "description": "Alergia/intolerancia a codeína: náuseas y estreñimiento intensos",
        "code": "ALG-SINT-005"
      }
    ],
    "followUpRecommendations": "Revisión en consulta de Traumatología en 10 días para control radiológico y de herida. Continuar fisioterapia 6 semanas. Retirada de puntos según evolución."
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con `Location`; `reportDateTime` en UTC (`2025-12-02T07:30:00Z`).

### Bundle (mapper actual)

- `Bundle.type = transaction`; `timestamp = 2025-12-02T07:30:00Z`; **13 entradas**.
- Orden: `Composition`, `Patient`, `Organization`, `Practitioner`, `Encounter`, `Condition`,
  `Procedure` ×2, `AllergyIntolerance`, `MedicationStatement` ×4.
- `Patient`: `Josefa Delgado Ramos`, `female`, `1939-01-30`, DNI `00000003A`, `AUT-SINT-1005`,
  dirección de Madrid y contactos.
- `Organization`: `Hospital Sintético A`, `CIAS-SINT-A`; `Practitioner`: `Dr. Álvaro Nieto
  Sanz`, `COL-SINT-1005`, `Traumatología y Cirugía Ortopédica`.
- `Encounter`: `class = EMER` (`URGENTE`), motivo de ingreso, servicio y `actualPeriod.end`.
- `Condition`: CIE-10 `S72.0`, `display` y `text` "Fractura del cuello del fémur izquierdo".
- `Procedure` ×2: artroplastia parcial de cadera izquierda y radiografía de cadera urgente.
- `AllergyIntolerance`: codeína, `ALG-SINT-005`, `recordedDate` = fecha del informe.
- `MedicationStatement` ×4: enoxaparina (28 días), paracetamol, tramadol y calcio/vitamina D3,
  con `dateAsserted`.
- `Composition` con **11 secciones**; "Recomendaciones generales" incluye las medidas de
  prevención de caídas y "Seguimiento" la revisión a 10 días y la fisioterapia de 6 semanas.

### Brecha / comportamiento deseable

- Las escalas de fragilidad, la valoración ASA y las constantes son solo narrativa; no se
  estructuran como `Observation` ni como evaluaciones.
- La alergia/intolerancia a codeína se registra como alergia sin diferenciar intolerancia.

## 5. Errores y avisos

- **Errores esperados:** ninguno.
- **Avisos esperados:** ninguno con la API actual. Deseable (no implementado): aviso por
  información de fragilidad y observaciones solo narrativas.

## 6. Criterio de aceptación

- [ ] `201 Created` y Bundle `transaction` con 13 entradas.
- [ ] `Condition.code` CIE-10 `S72.0` con descripción.
- [ ] Dos `Procedure`, una `AllergyIntolerance` y cuatro `MedicationStatement` con las pautas
      exactas (incluidos los 28 días de enoxaparina).
- [ ] Las 11 secciones están presentes y conservan el texto íntegro.
- [ ] La respuesta del API expone el informe creado y un `Location` siguiendo el contrato.

## 7. Riesgo clínico

**Medio.** La información crítica para el alta (diagnóstico, cirugía, profilaxis, analgesia,
prevención de caídas y seguimiento) se conserva. La falta de estructura de las observaciones y de
la valoración de fragilidad limita la detección automática de riesgos en una paciente de alto
riesgo, aunque el contenido narrativo permite la revisión clínica.
