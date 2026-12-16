# CP-HOS-04 — Hospital B: diabetes descompensada con LOINC en la narrativa de laboratorio

| Campo | Valor |
|---|---|
| **ID** | CP-HOS-04 |
| **Categoría** | C. Orígenes diferentes (CP-HOS) |
| **Hospital de origen** | Hospital Sintético B (`CIAS-SINT-B`) |
| **Aspectos evaluados** | 1 · Transformación FHIR R5; 2 · Significado clínico; 3 · Validación estructural; 4 · Identificación de errores |
| **Veredicto esperado con la API actual** | Aceptado — `201 Created` (brecha: LOINC y valores no estructurados) |
| **Riesgo clínico si se pierde el significado** | **Medio** |

## 1. Descripción y objetivo de la prueba

Mujer de 70 años con descompensación hiperglucémica de diabetes mellitus tipo 2. El Hospital B
envía el texto clínico en catalán/castellano y, dentro del resumen de laboratorio, incluye
códigos **LOINC** con sus magnitudes y unidades:

- `2345-7` Glucosa en suero `286 mg/dL`
- `2160-0` Creatinina en suero `1,2 mg/dL`
- `2951-2` Sodio `134 mmol/L`
- `2823-3` Potasio `4,6 mmol/L`
- `4544-3` Hemoglobina `12,1 g/dL`
- HbA1c `9,2 %` (sin LOINC informado)

El diagnóstico se informa con CIE-10 (`E11.9`).

Objetivo: evaluar qué hace la API cuando el origen aporta códigos LOINC y valores con unidades
en el único campo disponible (`laboratoryResultsSummary`, texto libre): comprobar que el texto
se conserva, que no se pierde ni corrompe el código de diagnóstico y evidenciar que **no se
generan `Observation`** con codificación LOINC ni valores estructurados.

## 2. Datos sintéticos y códigos

- Identidad, domicilio, contactos, centro y profesional **inventados**.
- Diagnóstico: **CIE-10 real `E11.9`** (*Diabetes mellitus tipo 2 sin complicaciones*).
- Códigos **LOINC reales** `2345-7`, `2160-0`, `2951-2`, `2823-3`, `4544-3` dentro del texto.
- Alergia: **código inventado a propósito `ALG-SINT-017`**.

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-HOS-04.json`](../entradas/CP-HOS-04.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-11-25T10:15:00+01:00",
    "responsibleProfessionalId": "COL-SINT-2004",
    "responsibleProfessionalName": "Dra. Anna Vilanova Puig",
    "responsibleService": "Medicina Interna"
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
    "firstName": "Núria",
    "firstSurname": "Costa",
    "secondSurname": "Fabra",
    "birthDate": "1955-01-12",
    "sexCode": "F",
    "documentType": "DNI",
    "documentNumber": "00000011B",
    "autonomicId": "AUT-SINT-2004",
    "address": {
      "roadType": "Carrer",
      "roadName": "del Mar",
      "buildingNumber": "19",
      "postalCode": "08003",
      "municipality": "Barcelona",
      "province": "Barcelona",
      "country": "ES"
    },
    "phone": "+34600000012",
    "email": "nuria.costa@example.test"
  },
  "careProcess": {
    "dischargeReason": "Control glucèmic acceptable, tolerància oral i absència de descompensació.",
    "admissionReason": "Descompensació de la diabetis mellitus tipus 2 amb hiperglucèmia i deshidratació lleu.",
    "admissionType": "INGRESO",
    "physicalExaminationSummary": "TA 132/78 mmHg, FC 84 bpm, T 36,6 °C, SatO2 97 %. Mucoses lleugerament seques. Exploració cardiopulmonar i abdominal sense troballes significatives.",
    "laboratoryResultsSummary": "LOINC 2345-7 Glucosa en suero: 286 mg/dL; LOINC 2160-0 Creatinina en suero: 1,2 mg/dL; LOINC 2951-2 Sodio: 134 mmol/L; LOINC 2823-3 Potasio: 4,6 mmol/L; LOINC 4544-3 Hemoglobina: 12,1 g/dL; HbA1c 9,2 %. Sin rangos de referencia informados.",
    "imagingResultsSummary": "Radiografía de tórax sin alteraciones agudas.",
    "otherTestsSummary": "ECG en ritmo sinusal sin alteraciones.",
    "clinicalEvolution": "Ingrés a Medicina Interna. Sèrum fisiològic, insulina pautada i educació diabetològica. Evolució favorable amb glucemies entre 140 i 180 mg/dL. Alta al quart dia.",
    "primaryDiagnosisDescription": "Descompensación hiperglucémica de diabetes mellitus tipo 2",
    "primaryDiagnosisCode": "E11.9",
    "procedures": [
      {
        "description": "Analítica sanguínea con perfil glucémico"
      }
    ],
    "dischargeTreatment": "Metformina 850 mg comprimidos, 1 comprimido cada 12 horas con las comidas. Insulina glargina 10 UI subcutánea cada 24 horas. Paracetamol 1 g si dolor.",
    "generalRecommendations": "Dieta pobre en azúcares simples, ejercicio suave diario y control de glucemia capilar. Acudir a urgencias si glucemia > 300 mg/dL, vómitos o somnolencia.",
    "dischargeMedications": [
      "Metformina 850 mg comprimidos, 1 comprimido cada 12 horas con las comidas",
      "Insulina glargina 100 UI/mL, 10 UI subcutáneas cada 24 horas",
      "Paracetamol 1 g comprimidos, 1 comprimido cada 8 horas si dolor"
    ],
    "allergies": [
      {
        "description": "Alergia a sulfamidas: exantema",
        "code": "ALG-SINT-017"
      }
    ],
    "followUpRecommendations": "Revisió a la consulta d'Endocrinologia en 14 dies amb registre de glucemies. Analítica amb HbA1c en 3 mesos."
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con `Location`; `reportDateTime` en UTC (`2025-11-25T09:15:00Z`).

### Bundle (mapper actual)

- `Bundle.type = transaction`; `timestamp = 2025-11-25T09:15:00Z`; **11 entradas**:
  `Composition`, `Patient`, `Organization`, `Practitioner`, `Encounter`, `Condition`,
  `Procedure`, `AllergyIntolerance`, `MedicationStatement` ×3.
- `Patient`: `Núria Costa Fabra`, `female`, `1955-01-12`, DNI `00000011B`, `AUT-SINT-2004`,
  dirección de Barcelona y contactos.
- `Organization`: `Hospital Sintético B`, `CIAS-SINT-B`.
- `Practitioner`: `Dra. Anna Vilanova Puig`, `COL-SINT-2004`, servicio `Medicina Interna`.
- `Encounter`: `class = IMP` (`INGRESO`), servicio `Medicina Interna` y `actualPeriod.end`.
- `Condition`: CIE-10 `E11.9` con descripción "Descompensación hiperglucémica de diabetes
  mellitus tipo 2" como `display` y `text` (correcto).
- `Procedure` ×1: "Analítica sanguínea con perfil glucémico", solo texto.
- `AllergyIntolerance`: sulfamidas, `ALG-SINT-017`, `recordedDate` = fecha del informe.
- `MedicationStatement` ×3: metformina, insulina glargina y paracetamol.
- `Composition`: **11 secciones**. La sección "Resultados de laboratorio" conserva literalmente
  los códigos y valores (`LOINC 2345-7 Glucosa en suero: 286 mg/dL`, etc.) como HTML narrativo.
- **No existe ningún recurso `Observation`** ni `DiagnosticReport`: los LOINC, valores y
  unidades solo viven dentro del texto.

### Brecha / comportamiento deseable

- Lo deseable sería un `Observation` por analito con `code.coding = {system: http://loinc.org,
  code: 2345-7, display: ...}`, `valueQuantity` con valor y unidad UCUM (`mg/dL`, `mmol/L`,
  `g/dL`) y, si se informa, `referenceRange`. La HbA1c sin LOINC debería ir como mínimo con su
  código LOINC `4548-4` si el origen lo aporta.
- Debería emitirse un aviso de que los códigos LOINC detectados en texto no se han estructurado
  y no son consultables.
- No se conserva el idioma catalán mediante etiqueta `language` (el texto sí se mantiene).

## 5. Errores y avisos

- **Errores esperados:** ninguno (el informe cumple el contrato).
- **Avisos esperados (no implementados):** aviso de observaciones con LOINC y unidades
  únicamente narrativas; posible aviso por HbA1c sin código LOINC.
- **Resultado actual:** `201`, texto íntegro, sin `Observation` y sin aviso → brecha.

## 6. Criterio de aceptación

- [ ] `201 Created`; Bundle `transaction` con 11 entradas.
- [ ] `Condition.code` CIE-10 `E11.9` (no se contamina con los LOINC del laboratorio).
- [ ] La sección "Resultados de laboratorio" conserva todos los códigos LOINC, valores y
      unidades literalmente.
- [ ] No hay `Observation` (comportamiento actual documentado).
- [ ] **Criterio de brecha:** si se exige estructura LOINC/UCUM o aviso por códigos no
      estructurados, el caso **falla**.

## 7. Riesgo clínico

**Medio.** Los valores y sus unidades siguen siendo legibles en la narrativa, por lo que un
profesional puede interpretarlos. Sin embargo, los códigos LOINC pierden su función
(identificación unívoca del analito) y no se pueden comparar ni agregar automáticamente; el
consumidor tendría que volver a extraerlos del texto con riesgo de error.
