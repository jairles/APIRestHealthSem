# CP-COM-03 — Insuficiencia cardíaca descompensada con fibrilación auricular

| Campo | Valor |
|---|---|
| **ID** | CP-COM-03 |
| **Categoría** | A. Datos completos (CP-COM) |
| **Hospital de origen** | Hospital Sintético B (`CIAS-SINT-B`) |
| **Aspectos evaluados** | 1 · Transformación FHIR R5; 2 · Significado clínico; 3 · Validación estructural |
| **Veredicto esperado con la API actual** | Aceptado — `201 Created` |
| **Riesgo clínico si se pierde el significado** | **Medio** |

## 1. Descripción y objetivo de la prueba

Mujer de 81 años con insuficiencia cardíaca congestiva descompensada y fibrilación auricular de
respuesta rápida. El informe incluye antecedentes, exploración con constantes, NT-proBNP,
troponina, iones y función renal con unidades, radiografía, ecocardiograma, ECG, evolución,
optimización del tratamiento y cinco medicamentos al alta.

Objetivo: evaluar un informe de cardiología con polifarmacia y dos procedimientos diagnósticos
(ecocardiograma y ECG) desde un centro con formato propio (Hospital B), comprobando la
conservación de medicación y alergia y la trazabilidad de la fecha.

## 2. Datos sintéticos y códigos

- Identidad, domicilio, teléfonos y correos **inventados**; centro y profesional ficticios.
- Diagnóstico: **CIE-10 real `I50.0`** (*Insuficiencia cardíaca congestiva*).
- Alergia: **código inventado a propósito `ALG-SINT-003`**.
- Procedimientos sin código.

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-COM-03.json`](../entradas/CP-COM-03.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-10-21T12:40:00+02:00",
    "responsibleProfessionalId": "COL-SINT-2003",
    "responsibleProfessionalName": "Dra. Núria Bosch Pujol",
    "responsibleService": "Cardiología"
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
    "firstName": "Carmen",
    "firstSurname": "Serrano",
    "secondSurname": "Ibarra",
    "birthDate": "1944-04-27",
    "sexCode": "F",
    "documentType": "DNI",
    "documentNumber": "00000002W",
    "autonomicId": "AUT-SINT-2003",
    "address": {
      "roadType": "Carrer",
      "roadName": "de la Marina",
      "buildingNumber": "8",
      "postalCode": "08003",
      "municipality": "Barcelona",
      "province": "Barcelona",
      "country": "ES"
    },
    "phone": "+34600000003",
    "email": "carmen.serrano@example.test"
  },
  "careProcess": {
    "dischargeReason": "Eupneica en reposo, sin ortopnea, edemas casi resueltos y frecuencia ventricular controlada.",
    "admissionReason": "Disnea progresiva de 5 días, ortopnea de dos almohadas, edemas en miembros inferiores y palpitaciones. Antecedente de fibrilación auricular paroxística en tratamiento con apixabán.",
    "admissionType": "URGENTE",
    "physicalExaminationSummary": "TA 142/88 mmHg, FC 118 lpm irregular, FR 24 rpm, T 36,7 °C, SatO2 91 % con FiO2 0,24. Ingurgitación yugular a 45°. Crepitantes bibasales. Edemas con fóvea hasta tercio medio de piernas. Ritmo cardíaco irregular sin soplos.",
    "laboratoryResultsSummary": "NT-proBNP 3.200 pg/mL; creatinina 1,4 mg/dL; urea 62 mg/dL; sodio 136 mmol/L; potasio 3,4 mmol/L; hemoglobina 11,8 g/dL; leucocitos 8.900/µL; TSH 2,1 mUI/L. Troponina I ultrasensible 18 ng/L (valor de referencia < 14 ng/L).",
    "imagingResultsSummary": "Radiografía de tórax: cardiomegalia con índice cardiotorácico 0,58, redistribución vascular y derrame pleural bilateral de predominio derecho. Ecocardiograma transtorácico: fracción de eyección del ventrículo izquierdo 35 %, dilatación auricular izquierda, insuficiencia mitral moderada.",
    "otherTestsSummary": "ECG: fibrilación auricular con respuesta ventricular rápida a 118 lpm, sin signos de isquemia aguda. No se realizó Holter durante el ingreso.",
    "clinicalEvolution": "Ingreso en Cardiología. Tratamiento diurético intravenoso, anticoagulación y control de frecuencia. Mejoría de la congestión con balance negativo de 4,5 kg en 4 días. Se optimizó el tratamiento de insuficiencia cardíaca y se ajustó apixabán según función renal. Alta estable.",
    "primaryDiagnosisDescription": "Insuficiencia cardíaca congestiva descompensada con fibrilación auricular de respuesta rápida",
    "primaryDiagnosisCode": "I50.0",
    "procedures": [
      {
        "description": "Ecocardiograma transtorácico"
      },
      {
        "description": "Electrocardiograma de 12 derivaciones"
      }
    ],
    "dischargeTreatment": "Furosemida 40 mg comprimidos, 1 comprimido cada 24 horas. Apixabán 5 mg comprimidos, 1 comprimido cada 12 horas. Bisoprolol 2,5 mg comprimidos, 1 comprimido cada 24 horas. Sacubitrilo/valsartán 49/51 mg comprimidos, 1 comprimido cada 12 horas. Atorvastatina 20 mg comprimidos, 1 comprimido cada 24 horas.",
    "generalRecommendations": "Control diario de peso y restricción moderada de sal. No suspender la anticoagulación. Acudir a urgencias si aumento de peso > 2 kg en 3 días, disnea de reposo o palpitaciones persistentes.",
    "dischargeMedications": [
      "Furosemida 40 mg comprimidos, 1 comprimido cada 24 horas",
      "Apixabán 5 mg comprimidos, 1 comprimido cada 12 horas",
      "Bisoprolol 2,5 mg comprimidos, 1 comprimido cada 24 horas",
      "Sacubitrilo/valsartán 49/51 mg comprimidos, 1 comprimido cada 12 horas",
      "Atorvastatina 20 mg comprimidos, 1 comprimido cada 24 horas"
    ],
    "allergies": [
      {
        "description": "Alergia a sulfamidas: rash cutáneo",
        "code": "ALG-SINT-003"
      }
    ],
    "followUpRecommendations": "Revisión en consulta de Insuficiencia Cardíaca en 7 días; analítica con función renal y potasio. Revisión por su médico de atención primaria en 48 horas."
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con `Location`; `reportDateTime` en UTC (`2025-10-21T10:40:00Z`).

### Bundle (mapper actual)

- `Bundle.type = transaction`; `timestamp = 2025-10-21T10:40:00Z`; **14 entradas**.
- Orden: `Composition`, `Patient`, `Organization`, `Practitioner`, `Encounter`, `Condition`,
  `Procedure` ×2, `AllergyIntolerance`, `MedicationStatement` ×5.
- `Patient`: `Carmen Serrano Ibarra`, `female`, `1944-04-27`, DNI `00000002W`, `AUT-SINT-2003`,
  dirección en Barcelona y contactos.
- `Organization`: `Hospital Sintético B`, `CIAS-SINT-B`, `contact` con dirección en Barcelona y
  teléfono/correo.
- `Practitioner`: `Dra. Núria Bosch Pujol`, `COL-SINT-2003`, servicio `Cardiología`.
- `Encounter`: `class = EMER` (`URGENTE`), `serviceType.text = Cardiología`,
  `actualPeriod.end` = fecha del informe.
- `Condition`: CIE-10 `I50.0` con la descripción completa como `display` y `text`.
- `Procedure` ×2: "Ecocardiograma transtorácico" y "Electrocardiograma de 12 derivaciones".
- `AllergyIntolerance`: sulfamidas, código `ALG-SINT-003`, `recordedDate` = fecha del informe.
- `MedicationStatement` ×5: furosemida, apixabán, bisoprolol, sacubitrilo/valsartán y
  atorvastatina, cada una como `medication.concept.text`, con `dateAsserted`.
- `Composition` con las **11 secciones** narrativas; el texto conserva los valores y unidades
  (NT-proBNP `pg/mL`, creatinina `mg/dL`, FEVI `%`, FC `lpm`, SatO2 `%`…).

### Brecha / comportamiento deseable

- No se generan `Observation` para NT-proBNP, electrolitos, función renal, troponina ni para las
  constantes; la FEVI y el ECG son narrativa.
- No se representa la fibrilación auricular como diagnóstico secundario: el contrato solo admite
  un diagnóstico principal (`I50.0`); la FA queda descrita en el texto.

## 5. Errores y avisos

- **Errores esperados:** ninguno.
- **Avisos esperados:** ninguno con la API actual. Deseable (no implementado): aviso de
  diagnósticos secundarios solo narrativos y de observaciones no estructuradas.

## 6. Criterio de aceptación

- [ ] `201 Created` y Bundle `transaction` con 14 entradas.
- [ ] `Condition.code.coding` = CIE-10 `I50.0` con `display` correcto.
- [ ] Cinco `MedicationStatement` con textos y `dateAsserted`.
- [ ] `Encounter.class` = `EMER`; `reason` y `serviceType` informados.
- [ ] Las 11 secciones de `Composition` incluyen los valores con sus unidades sin truncar.
- [ ] Evaluación de brecha: falla si se exige `Observation` estructurado para el laboratorio o la
      FEVI (limitación conocida).

## 7. Riesgo clínico

**Medio.** El tratamiento completo, la alergia y la evolución están disponibles y permiten
entender el alta. La falta de observaciones estructuradas y de un segundo diagnóstico codificado
(la fibrilación auricular) reduce la precisión semántica y puede dificultar el seguimiento
automatizado del paciente.
