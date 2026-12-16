# CP-HOS-01 — Hospital A: tromboembolismo pulmonar en castellano con CIE-10

| Campo | Valor |
|---|---|
| **ID** | CP-HOS-01 |
| **Categoría** | C. Orígenes diferentes (CP-HOS) |
| **Hospital de origen** | Hospital Sintético A (`CIAS-SINT-A`) |
| **Aspectos evaluados** | 1 · Transformación FHIR R5; 2 · Significado clínico; 3 · Validación estructural |
| **Veredicto esperado con la API actual** | Aceptado — `201 Created` |
| **Riesgo clínico si se pierde el significado** | **Bajo** |

## 1. Descripción y objetivo de la prueba

Varón de 64 años con tromboembolismo pulmonar agudo confirmado por angio-TC y trombosis venosa
profunda poplítea. Informe completo en castellano con terminología y códigos CIE-10 con punto
decimal (`I26.9`), exploración, dímero D, troponina, NT-proBNP, gasometría, imagen, ECG,
ecocardiograma, evolución, anticoagulación y seguimiento. Incluye una alergia a contraste yodado
con premedicación documentada para la angio-TC (para evitar una contradicción clínica).

Objetivo: servir de **referencia estándar del Hospital A** (formato y codificación esperados, en
castellano) frente a los otros orígenes, y comprobar que el mapper conserva código CIE-10,
alergia premedicada y anticoagulación.

## 2. Datos sintéticos y códigos

- Identidad, domicilio, contactos, centro y profesional **inventados**.
- Diagnóstico: **CIE-10 real `I26.9`** (*Embolia pulmonar sin mención de cor pulmonale agudo*).
- Alergia: **código inventado a propósito `ALG-SINT-009`**.
- Procedimientos solo con descripción (sin código).

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-HOS-01.json`](../entradas/CP-HOS-01.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-02-11T14:20:00+01:00",
    "responsibleProfessionalId": "COL-SINT-1009",
    "responsibleProfessionalName": "Dra. Beatriz Lara Pons",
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
    "firstName": "Ignacio",
    "firstSurname": "Bermúdez",
    "secondSurname": "Soto",
    "birthDate": "1961-04-22",
    "sexCode": "M",
    "documentType": "DNI",
    "documentNumber": "00000009D",
    "autonomicId": "AUT-SINT-1009",
    "address": {
      "roadType": "Calle",
      "roadName": "de los Pinos",
      "buildingNumber": "21",
      "postalCode": "28006",
      "municipality": "Madrid",
      "province": "Madrid",
      "country": "ES"
    },
    "phone": "+34600000009",
    "email": "ignacio.bermudez@example.test"
  },
  "careProcess": {
    "dischargeReason": "Estabilidad hemodinámica, disnea leve con esfuerzo, anticoagulación iniciada y educación completada.",
    "admissionReason": "Disnea súbita, dolor torácico pleurítico derecho y síncope en el contexto de viaje prolongado.",
    "admissionType": "URGENTE",
    "physicalExaminationSummary": "TA 108/70 mmHg, FC 104 lpm, FR 24 rpm, T 36,4 °C, SatO2 93 % con FiO2 0,21. Llene yugular normal. Murmullo vesicular conservado con hipoventilación en base derecha. Sin signos de trombosis venosa profunda en miembros inferiores.",
    "laboratoryResultsSummary": "Dímero D 4.250 ng/mL FEU; troponina I ultrasensible 12 ng/L; NT-proBNP 420 pg/mL; creatinina 0,95 mg/dL; gasometría arterial: pH 7,45, PaO2 68 mmHg, PaCO2 32 mmHg.",
    "imagingResultsSummary": "Angio-TC pulmonar: defecto de relleno en rama lobar inferior derecha y segmentaria izquierda. Ecografía doppler de miembros inferiores: trombosis venosa profunda poplítea derecha.",
    "otherTestsSummary": "ECG: taquicardia sinusal a 102 lpm, sobrecarga derecha leve. Ecocardiograma transtorácico: ventrículo derecho ligeramente dilatado, TAPSE 16 mm, sin trombos intracardíacos.",
    "clinicalEvolution": "Ingreso en Neumología con diagnóstico de tromboembolismo pulmonar de riesgo intermedio-bajo. Se inició anticoagulación con enoxaparina y se realizó transición precoz a apixabán. Estabilidad hemodinámica mantenida. Alta al quinto día con anticoagulación oral.",
    "primaryDiagnosisDescription": "Tromboembolismo pulmonar agudo",
    "primaryDiagnosisCode": "I26.9",
    "procedures": [
      {
        "description": "Angio-TC pulmonar"
      },
      {
        "description": "Ecografía doppler de miembros inferiores"
      }
    ],
    "dischargeTreatment": "Apixabán 5 mg comprimidos, 1 comprimido cada 12 horas durante al menos 3 meses. Paracetamol 1 g si dolor.",
    "generalRecommendations": "Anticoagulación estricta sin olvidos; evitar deportes de contacto; acudir a urgencias si disnea, hemoptisis, sangrado activo o dolor torácico.",
    "dischargeMedications": [
      "Apixabán 5 mg comprimidos, 1 comprimido cada 12 horas durante al menos 3 meses",
      "Paracetamol 1 g comprimidos, 1 comprimido cada 8 horas si dolor"
    ],
    "allergies": [
      {
        "description": "Alergia a contraste yodado: urticaria leve (premedicada con antihistamínico y corticoide para la angio-TC)",
        "code": "ALG-SINT-009"
      }
    ],
    "followUpRecommendations": "Revisión en consulta de Neumología en 3 meses para valorar duración de la anticoagulación. Analítica de control en 1 semana."
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con `Location`; `reportDateTime` en UTC (`2025-02-11T13:20:00Z`).

### Bundle (mapper actual)

- `Bundle.type = transaction`; `timestamp = 2025-02-11T13:20:00Z`; **11 entradas**:
  `Composition`, `Patient`, `Organization`, `Practitioner`, `Encounter`, `Condition`,
  `Procedure` ×2, `AllergyIntolerance`, `MedicationStatement` ×2.
- `Patient`: `Ignacio Bermúdez Soto`, `male`, `1961-04-22`, DNI `00000009D`,
  `AUT-SINT-1009`, dirección de Madrid y contactos.
- `Organization`: `Hospital Sintético A`, `CIAS-SINT-A`, contacto completo.
- `Practitioner`: `Dra. Beatriz Lara Pons`, `COL-SINT-1009`, servicio `Neumología`.
- `Encounter`: `class = EMER` (`URGENTE`), servicio `Neumología`, motivo de ingreso y
  `actualPeriod.end`.
- `Condition`: `code.coding` CIE-10 `I26.9`, `display` y `text` "Tromboembolismo pulmonar agudo".
- `Procedure` ×2: angio-TC pulmonar y ecografía doppler de miembros inferiores (solo `text`).
- `AllergyIntolerance`: contraste yodado, `ALG-SINT-009`, `recordedDate` = fecha del informe;
  el texto conserva la premedicación.
- `MedicationStatement` ×2: apixabán 5 mg cada 12 h ≥ 3 meses y paracetamol.
- `Composition`: **11 secciones** con el texto completo; "Otras pruebas" incluye ECG y
  ecocardiograma con TAPSE 16 mm.

### Brecha / comportamiento deseable

- Dímero D, troponina, NT-proBNP, gasometría, TAPSE y ECG quedan como narrativa; no hay
  `Observation` ni `DiagnosticReport`.
- No se usan códigos de procedimiento, por lo que no se ejerce la codificación de `Procedure`.

## 5. Errores y avisos

- **Errores esperados:** ninguno.
- **Avisos esperados:** ninguno con la API actual. Deseable (no implementado): aviso de
  observaciones solo narrativas.

## 6. Criterio de aceptación

- [ ] `201 Created`; Bundle `transaction` con 11 entradas.
- [ ] `Condition.code.coding` = CIE-10 `I26.9` con `display` correcto.
- [ ] Dos `Procedure`, una alergia con premedicación en el texto y dos `MedicationStatement`.
- [ ] Las 11 secciones están presentes y conservan los valores y unidades.
- [ ] La fecha se interpreta con el offset `+01:00` y se registra en UTC sin desplazamiento.

## 7. Riesgo clínico

**Bajo.** El diagnóstico, la alergia con su premedicación, el tratamiento anticoagulante y las
advertencias de alarma están íntegros y legibles. Las observaciones no estructuradas son la
limitación común del contrato, pero no impiden reconstruir el episodio.
