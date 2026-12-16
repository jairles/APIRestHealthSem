# CP-AMB-03 — Unidades incompatibles y valores fuera de rango clínico

| Campo | Valor |
|---|---|
| **ID** | CP-AMB-03 |
| **Categoría** | D. Situaciones ambiguas o de error (CP-AMB) |
| **Hospital de origen** | Hospital Sintético C (`CIAS-SINT-C`) |
| **Aspectos evaluados** | 2 · Significado clínico; 3 · Validación estructural; 4 · Identificación de errores |
| **Veredicto esperado con la API actual** | Aceptado — `201 Created` sin validación (brecha) |
| **Riesgo clínico si se pierde el significado** | **Alto** |

## 1. Descripción y objetivo de la prueba

Mujer de 61 años con shock séptico de origen urinario. El texto de exploración y laboratorio
contiene **unidades incompatibles y valores fisiológicamente imposibles**:

- Exploración: `TA 120/80 cmHg` (unidad errónea), `FC -20 lpm` (frecuencia negativa),
  `T 48 °C` (hipertermia incompatible con supervivencia sin soporte), `SatO2 150 %` (por encima
  del máximo físico) y `peso 70 kg` (correcto como control).
- Laboratorio: `Creatinina 0,9 UI/L` (unidad incompatible), `potasio 9,5 mmol/L`,
  `pH arterial 6,1`, `glucemia 2.500 mg/dL`, `hemoglobina 13,2 mg/L` (unidad errónea, debería ser
  g/dL) y `sodio 98 mmol/L`.

El resto del informe es válido formalmente.

Objetivo: evaluar si la API detecta unidades incompatibles o valores fuera de rangos plausibles.
Al no existir campos estructurados ni validación de contenido textual, el mapper acepta el
informe, conserva literalmente los valores imposibles en la narrativa y no emite ningún aviso.

## 2. Datos sintéticos y códigos

- Identidad, domicilio, contactos, centro y profesional **inventados**.
- Diagnóstico: **CIE-10 real `A41.9`** (*Sepsis no especificada*).
- Alergia informada solo como texto ("Sin alergias conocidas"), sin código.
- Los valores y unidades erróneos son **inventados a propósito** para la prueba.

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-AMB-03.json`](../entradas/CP-AMB-03.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-09-03T19:45:00+02:00",
    "responsibleProfessionalId": "COL-SINT-3022",
    "responsibleProfessionalName": "Dra. Clara Ríos Pardo",
    "responsibleService": "Medicina Intensiva"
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
    "firstName": "Julia",
    "firstSurname": "Cano",
    "secondSurname": "Prieto",
    "birthDate": "1964-12-02",
    "sexCode": "F",
    "documentType": "DNI",
    "documentNumber": "00000014Z",
    "address": {
      "roadType": "Calle",
      "roadName": "de la Playa",
      "buildingNumber": "7",
      "postalCode": "29016",
      "municipality": "Málaga",
      "province": "Málaga",
      "country": "ES"
    },
    "phone": "+34600000016",
    "email": "julia.cano@example.test"
  },
  "careProcess": {
    "dischargeReason": "Estabilidad clínica al alta.",
    "admissionReason": "Fiebre, confusión y deterioro del estado general en paciente diabética.",
    "admissionType": "URGENTE",
    "physicalExaminationSummary": "TA 120/80 cmHg, FC -20 lpm, T 48 °C, SatO2 150 %, peso 70 kg.",
    "laboratoryResultsSummary": "Creatinina 0,9 UI/L; potasio 9,5 mmol/L; pH arterial 6,1; glucemia 2.500 mg/dL; hemoglobina 13,2 mg/L; sodio 98 mmol/L.",
    "imagingResultsSummary": "Radiografía de tórax sin alteraciones.",
    "primaryDiagnosisDescription": "Shock séptico de origen urinario",
    "primaryDiagnosisCode": "A41.9",
    "procedures": [
      {
        "description": "Analítica sanguínea urgente"
      }
    ],
    "dischargeTreatment": "Tratamiento antibiótico según antibiograma completado.",
    "generalRecommendations": "Control por atención primaria.",
    "dischargeMedications": [
      "Paracetamol 1 g comprimidos, 1 comprimido cada 8 horas si fiebre"
    ],
    "allergies": [
      {
        "description": "Sin alergias conocidas"
      }
    ],
    "followUpRecommendations": "Revisión en consulta de Medicina Interna en 1 semana."
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con `Location`; `reportDateTime` en UTC (`2025-09-03T17:45:00Z`).

### Bundle (mapper actual)

- `Bundle.type = transaction`; `timestamp = 2025-09-03T17:45:00Z`; **9 entradas**:
  `Composition`, `Patient`, `Organization`, `Practitioner`, `Encounter`, `Condition`,
  `Procedure`, `AllergyIntolerance`, `MedicationStatement`.
- `Encounter`: `class = EMER` (`URGENTE`), `Medicina Intensiva`.
- `Condition`: CIE-10 `A41.9` "Shock séptico de origen urinario".
- `Procedure`: "Analítica sanguínea urgente".
- `AllergyIntolerance`: `code.text = "Sin alergias conocidas"` (sin `coding`).
- `MedicationStatement`: paracetamol 1 g/8 h.
- `Composition`: **9 secciones** — "Exploración física" contiene literalmente "TA 120/80 cmHg,
  FC -20 lpm, T 48 °C, SatO2 150 %" y "Resultados de laboratorio" contiene "Creatinina 0,9
  UI/L; potasio 9,5 mmol/L; pH arterial 6,1; glucemia 2.500 mg/dL; hemoglobina 13,2 mg/L; sodio
  98 mmol/L".
- No existen `Observation` ni validación de unidades o rangos; no hay avisos.

### Brecha / comportamiento deseable

- Lo deseable sería rechazar o advertir, al menos:
  - unidades no válidas para el parámetro (TA en `cmHg`, hemoglobina en `mg/L`, creatinina en
    `UI/L`);
  - valores fuera de rango fisiológicamente posible (FC negativa, SatO2 > 100 %, T 48 °C,
    pH 6,1, potasio 9,5 mmol/L, sodio 98 mmol/L);
  - posible error de coma decimal o de unidad (p. ej., glucemia 2.500 mg/dL, hemoglobina 13,2
    mg/L).
- Requiere modelos estructurados de observación y validación por parámetro, inexistentes hoy.

## 5. Errores y avisos

- **Errores esperados:** ninguno con la API actual (todos los campos son cadenas de texto
  válidas).
- **Avisos esperados (no implementados):** unidades incompatibles y valores fuera de rango
  clínico en exploración y laboratorio.
- **Resultado actual:** `201` con los valores imposibles conservados tal cual, **sin** aviso →
  brecha de riesgo alto.

## 6. Criterio de aceptación

- [ ] `201 Created`; Bundle `transaction` con 9 entradas.
- [ ] `Condition.code` CIE-10 `A41.9`.
- [ ] Las secciones "Exploración física" y "Resultados de laboratorio" reproducen literalmente
      los valores y unidades erróneos (evidencia de que no hay validación).
- [ ] **Criterio de corrección clínica (hoy falla):** el API debería rechazar o avisar de las
      unidades incompatibles y de los valores fuera de rango.
- [ ] Control negativo: los datos válidos del mismo informe (peso 70 kg, TA 110/70 mmHg en
      otras secciones si las hubiera) no deben disparar falsos positivos.

## 7. Riesgo clínico

**Alto.** Valores como potasio 9,5 mmol/L, pH 6,1, FC -20 lpm o SatO2 150 % son incompatibles
con la vida o con el propio dato; si se integran sin alerta en una historia clínica, pueden
provocar decisiones erróneas, ocultar errores de transcripción o contaminar bases de datos
clínicas. La narrativa conserva el texto, pero no se marca como sospechoso.
