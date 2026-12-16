# CP-COM-02 — Colecistitis aguda litiásica con colecistectomía laparoscópica

| Campo | Valor |
|---|---|
| **ID** | CP-COM-02 |
| **Categoría** | A. Datos completos (CP-COM) |
| **Hospital de origen** | Hospital Sintético A (`CIAS-SINT-A`) |
| **Aspectos evaluados** | 1 · Transformación FHIR R5; 2 · Significado clínico; 3 · Validación estructural |
| **Veredicto esperado con la API actual** | Aceptado — `201 Created` |
| **Riesgo clínico si se pierde el significado** | **Medio** |

## 1. Descripción y objetivo de la prueba

Varón de 58 años con colecistitis aguda litiásica intervenido de urgencia mediante
colecistectomía laparoscópica. Informe quirúrgico completo con exploración, analítica con
unidades, ecografía y TC, ECG y grupo sanguíneo, evolución postoperatoria, tratamiento
antibiótico, analgesia, profilaxis tromboembólica y seguimiento.

Objetivo: verificar la transformación de un informe quirúrgico completo, especialmente la
conservación de dos procedimientos y de la alergia a AINE sin contradicción con la medicación
pautada, y la generación correcta de la alergia y las tres prescripciones.

## 2. Datos sintéticos y códigos

- Identidad, domicilio, teléfonos y correos **inventados**.
- Diagnóstico: **CIE-10 real `K80.0`** (*Cálculo de la vesícula biliar con colecistitis aguda*).
- Alergia: **código inventado a propósito `ALG-SINT-002`**.
- Los procedimientos se informan solo con descripción (sin código).

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-COM-02.json`](../entradas/CP-COM-02.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-09-17T09:05:00+02:00",
    "responsibleProfessionalId": "COL-SINT-1002",
    "responsibleProfessionalName": "Dr. Andrés Molina Vega",
    "responsibleService": "Cirugía General y del Aparato Digestivo"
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
    "firstName": "Javier",
    "firstSurname": "Ortega",
    "secondSurname": "Campos",
    "birthDate": "1967-07-09",
    "sexCode": "M",
    "documentType": "DNI",
    "documentNumber": "00000001R",
    "autonomicId": "AUT-SINT-1002",
    "address": {
      "roadType": "Avenida",
      "roadName": "de la Constitución",
      "buildingNumber": "42",
      "postalCode": "28004",
      "municipality": "Madrid",
      "province": "Madrid",
      "country": "ES"
    },
    "phone": "+34600000002",
    "email": "javier.ortega@example.test"
  },
  "careProcess": {
    "dischargeReason": "Buen estado general, tolerancia oral completa, heridas laparoscópicas limpias y ausencia de fiebre.",
    "admissionReason": "Dolor en hipocondrio derecho de 12 horas de evolución, continuo, con náuseas, vómitos y fiebre de 37,8 °C. Sin ictericia.",
    "admissionType": "URGENTE",
    "physicalExaminationSummary": "TA 134/82 mmHg, FC 88 lpm, T 37,6 °C. Abdomen blando con dolor a la palpación en hipocondrio derecho y signo de Murphy positivo. Sin defensa generalizada. Resto de exploración normal.",
    "laboratoryResultsSummary": "Leucocitos 13.800/µL con neutrofilia 82 %; PCR 52 mg/L; bilirrubina total 1,4 mg/dL; ALT 68 U/L; AST 41 U/L; fosfatasa alcalina 130 U/L; amilasa 62 U/L; creatinina 0,9 mg/dL.",
    "imagingResultsSummary": "Ecografía abdominal: vesícula biliar distendida con pared engrosada de 5 mm, líquido perivesicular y múltiples cálculos en su interior. Vía biliar intrahepática no dilatada. TC abdominal sin colección ni perforación.",
    "otherTestsSummary": "ECG en ritmo sinusal a 86 lpm. Grupo sanguíneo A Rh positivo con pruebas cruzadas sin incidencias.",
    "clinicalEvolution": "Ingreso en cirugía con diagnóstico de colecistitis aguda litiásica. Tratamiento antibiótico intravenoso y analgesia; se realizó colecistectomía laparoscópica urgente sin incidencias. Postoperatorio favorable con tolerancia oral progresiva y control del dolor con analgesia pautada. Alta al tercer día postoperatorio.",
    "primaryDiagnosisDescription": "Colecistitis aguda litiásica (colelitiasis con colecistitis aguda)",
    "primaryDiagnosisCode": "K80.0",
    "procedures": [
      {
        "description": "Colecistectomía laparoscópica urgente"
      },
      {
        "description": "Ecografía abdominal urgente"
      }
    ],
    "dischargeTreatment": "Cefuroxima 500 mg comprimidos, 1 comprimido cada 12 horas durante 5 días. Paracetamol 1 g cada 8 horas si dolor. Enoxaparina 40 mg subcutánea cada 24 horas durante 7 días.",
    "generalRecommendations": "Dieta pobre en grasas durante 2 semanas, deambulación precoz y cuidado de las heridas quirúrgicas. Acudir a urgencias si fiebre, dolor intenso, vómitos o supuración de heridas.",
    "dischargeMedications": [
      "Cefuroxima 500 mg comprimidos, 1 comprimido cada 12 horas durante 5 días",
      "Paracetamol 1 g comprimidos, 1 comprimido cada 8 horas si dolor",
      "Enoxaparina 40 mg inyectable subcutáneo, 1 dosis cada 24 horas durante 7 días"
    ],
    "allergies": [
      {
        "description": "Alergia a los AINE: broncoespasmo leve",
        "code": "ALG-SINT-002"
      }
    ],
    "followUpRecommendations": "Revisión en consulta de Cirugía General en 10 días para valorar heridas y resultado de anatomía patológica. Retirada de puntos según indicación."
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con `Location`; `reportDateTime` en la respuesta normalizado a UTC
  (`2025-09-17T07:05:00Z`).

### Bundle (mapper actual)

- `Bundle.type = transaction`; `timestamp = 2025-09-17T07:05:00Z`; **12 entradas**.
- Orden: `Composition`, `Patient` (PUT), `Organization` (PUT), `Practitioner` (PUT),
  `Encounter` (POST), `Condition` (POST), `Procedure` ×2 (POST, índices 0–1),
  `AllergyIntolerance` (POST), `MedicationStatement` ×3 (POST, índices 0–2).
- `Patient`: `Tomás Ortega Campos`, `male`, nacimiento `1967-07-09`, DNI `00000001R`,
  `autonomicId` `AUT-SINT-1002`, dirección y contactos completos.
- `Organization`: `Hospital Sintético A`, `CIAS-SINT-A`, contacto con dirección y `telecom`.
- `Practitioner`: `Dr. Andrés Molina Vega`, `COL-SINT-1002`, servicio `Cirugía General y del
  Aparato Digestivo`.
- `Encounter`: `class = EMER` (`URGENTE`), `serviceType.text = "Cirugía General y del Aparato
  Digestivo"`, motivo de ingreso como `reason`, `actualPeriod.end` = fecha del informe.
- `Condition`: `code.coding.system = http://hl7.org/fhir/sid/icd-10`, `code = K80.0`,
  `display` y `text` = "Colecistitis aguda litiásica (colelitiasis con colecistitis aguda)".
- `Procedure` ×2: "Colecistectomía laparoscópica urgente" y "Ecografía abdominal urgente", en
  `code.text`, sin `coding`, `status = completed`.
- `AllergyIntolerance`: "Alergia a los AINE: broncoespasmo leve" con código `ALG-SINT-002` en
  sistema local de alergias y `recordedDate` = fecha del informe.
- `MedicationStatement` ×3: cefuroxima, paracetamol y enoxaparina, con `status = recorded` y
  `dateAsserted` = fecha del informe.
- `Composition`: `status = final`, LOINC `18842-5`, fecha del informe, título "Informe de alta
  hospitalaria", `subject`, `author`, `custodian`, `encounter` y **11 secciones** (todas las
  secciones narrativas tienen texto en este caso).

### Brecha / comportamiento deseable

- Analítica, ecografía y TC permanecen como texto; no hay `Observation` ni `DiagnosticReport`
  estructurados.
- El código local `ALG-SINT-002` no permite interoperar con catálogos de alergias.

## 5. Errores y avisos

- **Errores esperados:** ninguno.
- **Avisos esperados:** ninguno con la API actual. Deseable (no implementado): aviso de
  observaciones solo narrativas.

## 6. Criterio de aceptación

- [ ] `201 Created` con el informe y `Location`.
- [ ] Bundle `transaction` con 12 entradas y `Composition` en primera posición.
- [ ] `Condition.code` con CIE-10 `K80.0` y descripción en `display`/`text`.
- [ ] Dos `Procedure` con las descripciones exactas y sin `coding`.
- [ ] Una `AllergyIntolerance` con `ALG-SINT-002` y `recordedDate`.
- [ ] Tres `MedicationStatement` con las pautas de cefuroxima, paracetamol y enoxaparina.
- [ ] Las 11 secciones de `Composition` presentes con los textos completos.

## 7. Riesgo clínico

**Medio.** El diagnóstico quirúrgico, el procedimiento realizado, la alergia y el tratamiento al
alta se conservan con fidelidad. La pérdida de estructura en analítica e imagen impide
explotación automática de los hallazgos, aunque su contenido sigue disponible para lectura
humana.
