# CP-AMB-02 — Contradicciones entre código y texto, sexo y tipo de ingreso

| Campo | Valor |
|---|---|
| **ID** | CP-AMB-02 |
| **Categoría** | D. Situaciones ambiguas o de error (CP-AMB) |
| **Hospital de origen** | Hospital Sintético B (`CIAS-SINT-B`) |
| **Aspectos evaluados** | 2 · Significado clínico; 4 · Identificación de errores |
| **Veredicto esperado con la API actual** | Aceptado — `201 Created` sin detección (brecha) |
| **Riesgo clínico si se pierde el significado** | **Alto** |

## 1. Descripción y objetivo de la prueba

Informe de un paciente de 68 años con **tres contradicciones clínicas deliberadas** entre
distintos campos del mismo mensaje:

1. **Código frente a descripción del diagnóstico**: `primaryDiagnosisCode = "I20.8"` (angina
   estable, CIE-10) mientras `primaryDiagnosisDescription = "Neumonía adquirida en la
   comunidad"`.
2. **Sexo del paciente frente a la narrativa**: `patient.sexCode = "M"` y nombre "Jordi", pero la
   anamnesis y la evolución describen a una "mujer"/"la paciente". La edad (68 años) sí es
   coherente.
3. **Tipo de ingreso frente a la narrativa**: `admissionType = "URGENTE"`, pero la evolución
   indica que "ingresó de forma programada para estudio de disnea".

El resto de campos es formalmente válido para que la petición pase la validación estructural.

Objetivo: comprobar si la API detecta incoherencias semánticas internas. Con el comportamiento
actual el informe se acepta y el `Condition` queda con el código de angina y el texto de
neumonía; además el `Encounter` se clasifica como urgencia y el `Patient` como varón.

## 2. Datos sintéticos y códigos

- Identidad, domicilio, contactos, centro y profesional **inventados**.
- Código usado en la contradicción: **CIE-10 real `I20.8`** (*Angina estable*), que no
  corresponde a la descripción informada.
- Alergia: **código inventado a propósito `ALG-SINT-021`** (no relacionada con las
  contradicciones).

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-AMB-02.json`](../entradas/CP-AMB-02.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-10-08T11:30:00+02:00",
    "responsibleProfessionalId": "COL-SINT-2021",
    "responsibleProfessionalName": "Dra. Laia Ferrán Soler",
    "responsibleService": "Neumología"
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
    "firstName": "Jordi",
    "firstSurname": "Mas",
    "secondSurname": "Gibert",
    "birthDate": "1957-03-14",
    "sexCode": "M",
    "documentType": "DNI",
    "documentNumber": "00000013J",
    "address": {
      "roadType": "Carrer",
      "roadName": "de la Pau",
      "buildingNumber": "12",
      "postalCode": "08001",
      "municipality": "Barcelona",
      "province": "Barcelona",
      "country": "ES"
    },
    "phone": "+34600000015",
    "email": "jordi.mas@example.test"
  },
  "careProcess": {
    "dischargeReason": "Mejoría clínica y estabilidad respiratoria.",
    "admissionReason": "Mujer de 68 años con disnea progresiva y fiebre de 4 días.",
    "admissionType": "URGENTE",
    "physicalExaminationSummary": "Paciente consciente; TA 120/70 mmHg, FC 90 lpm, SatO2 94 %.",
    "laboratoryResultsSummary": "Leucocitos 11.200/µL, PCR 45 mg/L.",
    "imagingResultsSummary": "Radiografía de tórax: infiltrado intersticial bilateral.",
    "clinicalEvolution": "La paciente ingresó de forma programada para estudio de disnea. Se completó antibioterapia empírica y evolución favorable. Alta.",
    "primaryDiagnosisDescription": "Neumonía adquirida en la comunidad",
    "primaryDiagnosisCode": "I20.8",
    "procedures": [
      {
        "description": "Radiografía de tórax"
      }
    ],
    "dischargeTreatment": "Levofloxacino 500 mg cada 24 horas durante 5 días.",
    "generalRecommendations": "Control por su médico de atención primaria.",
    "dischargeMedications": [
      "Levofloxacino 500 mg comprimidos, 1 comprimido cada 24 horas durante 5 días"
    ],
    "allergies": [
      {
        "description": "Alergia a penicilina: exantema",
        "code": "ALG-SINT-021"
      }
    ],
    "followUpRecommendations": "Revisión en consulta en 7 días."
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con `Location`; `reportDateTime` en UTC (`2025-10-08T09:30:00Z`).

### Bundle (mapper actual)

- `Bundle.type = transaction`; `timestamp = 2025-10-08T09:30:00Z`; **9 entradas**:
  `Composition`, `Patient`, `Organization`, `Practitioner`, `Encounter`, `Condition`,
  `Procedure`, `AllergyIntolerance`, `MedicationStatement`.
- `Patient`: `Jordi Mas Gibert`, `gender = male` (`sexCode = M`), nacimiento `1957-03-14`; la
  narrativa dice "mujer de 68 años".
- `Encounter`: `class = EMER` porque `admissionType = "URGENTE"` contiene `URG`; la sección
  "Evolución clínica" dice "ingresó de forma programada".
- `Condition`: `code.text = "Neumonía adquirida en la comunidad"`; `code.coding = { system:
  "http://hl7.org/fhir/sid/icd-10", code: "I20.8", display: "Neumonía adquirida en la
  comunidad" }` — el **código no corresponde al texto**.
- `Procedure`: "Radiografía de tórax". `AllergyIntolerance`: penicilina `ALG-SINT-021`.
  `MedicationStatement`: levofloxacino 500 mg/24 h.
- `Composition`: **10 secciones** ("Motivo de ingreso", "Motivo de alta", "Diagnóstico
  principal", "Exploración física", "Resultados de laboratorio", "Resultados de imagen",
  "Evolución clínica", "Tratamiento al alta", "Recomendaciones generales", "Seguimiento").

### Brecha / comportamiento deseable

- No existe validación de coherencia interna. Lo deseable sería rechazar o al menos avisar:
  - *"El código `I20.8` no corresponde a la descripción 'Neumonía adquirida en la comunidad'"*.
  - *"`patient.sexCode = M` no concuerda con la narrativa que describe a una paciente mujer"*.
  - *"`admissionType = URGENTE` contradice la evolución que indica ingreso programado"*.
- La validación contra catálogo CIE-10 (o un diccionario de displays aceptados) y reglas
  cruzadas sobre textos son requisitos de una fase posterior; hoy no existen.

## 5. Errores y avisos

- **Errores esperados:** ninguno con la API actual (el JSON cumple el contrato).
- **Avisos esperados (no implementados):** tres contradicciones internas (código–descripción,
  sexo–narrativa, tipo de ingreso–narrativa).
- **Resultado actual:** `201` con el `Condition` incoherente y el `Encounter` clasificado como
  urgencia, **sin** aviso → brecha de riesgo alto.

## 6. Criterio de aceptación

- [ ] `201 Created`; Bundle `transaction` con 9 entradas.
- [ ] Se observa que `Condition.code.coding.code = I20.8` conviviendo con
      `code.text = "Neumonía adquirida en la comunidad"` y `display` igual al texto.
- [ ] Se observa `Patient.gender = male` y `Encounter.class = EMER` pese a la narrativa.
- [ ] **Criterio de corrección semántica (hoy falla):** el API debería rechazar o avisar de las
      tres contradicciones.
- [ ] Si no se implementa la detección, se registra como brecha de riesgo alto.

## 7. Riesgo clínico

**Alto.** Un consumidor que use el código `I20.8` tratará el episodio como angina estable aunque
el tratamiento prescrito (levofloxacino) y el texto correspondan a una neumonía; el sexo y el
tipo de ingreso erróneos pueden afectar a la clasificación del riesgo y a estudios
epidemiológicos. El diagnóstico codificado incorrecto es un dato clínico directamente engañoso
y difícil de detectar en el Bundle.
