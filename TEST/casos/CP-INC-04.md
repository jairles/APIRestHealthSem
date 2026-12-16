# CP-INC-04 — Resultados de laboratorio sin unidades, valores ni rangos

| Campo | Valor |
|---|---|
| **ID** | CP-INC-04 |
| **Categoría** | B. Datos incompletos (CP-INC) |
| **Hospital de origen** | Hospital Sintético C (`CIAS-SINT-C`) |
| **Aspectos evaluados** | 2 · Significado clínico; 3 · Validación estructural; 4 · Identificación de errores |
| **Veredicto esperado con la API actual** | Aceptado — `201 Created` (sin aviso; **brecha**) |
| **Riesgo clínico si se pierde el significado** | **Medio** |

## 1. Descripción y objetivo de la prueba

Mujer de 63 años con anemia ferropénica en estudio. El resumen de laboratorio se envía con
descripciones cualitativas sin cifras, unidades ni rangos de referencia: "glucemia elevada",
"hemoglobina baja", "función renal conservada", "reactantes de fase aguda aumentados". El resto
del informe es válido aunque incompleto.

Objetivo: evaluar qué ocurre cuando una observación clínica llega **sin unidades ni valores
cuantificables**: la API debe aceptarla sin romper el mapeo, conservar el texto y, deseablemente,
advertir de la falta de unidades/rangos para que el dato no se interprete erróneamente.

## 2. Datos sintéticos y códigos

- Identidad, domicilio y contactos **inventados**; centro y profesional ficticios.
- Diagnóstico: **CIE-10 real `D50.9`** (*Anemia por deficiencia de hierro, no especificada*).
- No se usan códigos de laboratorio reales; no hay procedimientos, alergias ni medicación
  codificada.

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-INC-04.json`](../entradas/CP-INC-04.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-07-22T13:10:00+02:00",
    "responsibleProfessionalId": "COL-SINT-3014",
    "responsibleProfessionalName": "Dra. Clara Ríos Pardo",
    "responsibleService": "Medicina Interna"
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
    "firstName": "Rosa",
    "firstSurname": "Mendoza",
    "secondSurname": "Arias",
    "birthDate": "1962-06-14",
    "sexCode": "F",
    "documentType": "DNI",
    "documentNumber": "00000007F",
    "autonomicId": "AUT-SINT-3014",
    "address": {
      "roadType": "Calle",
      "roadName": "de la Alameda",
      "buildingNumber": "22",
      "postalCode": "29012",
      "municipality": "Málaga",
      "province": "Málaga",
      "country": "ES"
    },
    "phone": "+34600000007",
    "email": "rosa.mendoza@example.test"
  },
  "careProcess": {
    "dischargeReason": "Mejoría del estado general y tolerancia oral.",
    "admissionReason": "Astenia, anorexia y pérdida de peso de 3 semanas.",
    "admissionType": "INGRESO",
    "laboratoryResultsSummary": "Glucemia elevada; hemoglobina baja; función renal conservada; perfil hepático sin alteraciones relevantes; reactantes de fase aguda aumentados.",
    "primaryDiagnosisDescription": "Anemia ferropénica en estudio",
    "primaryDiagnosisCode": "D50.9",
    "dischargeTreatment": "Hierro oral 80 mg cada 24 horas.",
    "dischargeMedications": [
      "Hierro oral 80 mg comprimidos, 1 comprimido cada 24 horas"
    ],
    "followUpRecommendations": "Revisión en consulta con resultados del estudio digestivo en 2 semanas."
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con `Location`; `reportDateTime` en UTC (`2025-07-22T11:10:00Z`).

### Bundle (mapper actual)

- `Bundle.type = transaction`; `timestamp = 2025-07-22T11:10:00Z`; **7 entradas**:
  `Composition`, `Patient`, `Organization`, `Practitioner`, `Encounter`, `Condition`,
  `MedicationStatement` (hierro oral).
- `Patient`: `Rosa Mendoza Arias`, `female`, `1962-06-14`, DNI `00000007F`, `AUT-SINT-3014`,
  dirección y contactos.
- `Encounter`: `class = IMP` (`INGRESO`), servicio `Medicina Interna`, motivo de ingreso,
  `actualPeriod.end` = fecha del informe.
- `Condition`: CIE-10 `D50.9` con descripción "Anemia ferropénica en estudio" como `display` y
  `text`.
- `MedicationStatement`: "Hierro oral 80 mg comprimidos, 1 comprimido cada 24 horas", con
  `dateAsserted`.
- `Composition`: **6 secciones** — "Motivo de ingreso", "Motivo de alta", "Diagnóstico
  principal", "Resultados de laboratorio", "Tratamiento al alta" y "Seguimiento". La sección de
  laboratorio contiene literalmente las frases cualitativas, sin `<`, `>` ni `&`.
- **No se generan `Observation`**: los resultados no tienen valor numérico, unidad ni rango de
  referencia, y el contrato tampoco ofrece campos estructurados para ellos.

### Brecha / comportamiento deseable

- El mapper no emite ninguna advertencia cuando el resumen de laboratorio carece de cifras,
  unidades o rangos; el cliente recibe `201` sin avisos.
- Lo deseable sería una advertencia del tipo: *"Resultados de laboratorio sin valores numéricos,
  unidades ni rangos de referencia; no se pueden interpretar ni comparar"*, y/o una
  representación estructurada con campos obligatorios de valor, unidad y rango.

## 5. Errores y avisos

- **Errores esperados:** ninguno (el informe es válido según el contrato).
- **Avisos esperados (no implementados):** advertencia por ausencia de valores, unidades y
  rangos de referencia en el laboratorio.
- **Resultado actual:** `201` y texto conservado, **sin** aviso → la expectativa de aviso se
  registra como brecha.

## 6. Criterio de aceptación

- [ ] `201 Created`; Bundle `transaction` con 7 entradas y sin errores de mapeo.
- [ ] `Condition.code` CIE-10 `D50.9`.
- [ ] La sección "Resultados de laboratorio" conserva literalmente el texto cualitativo.
- [ ] No hay `Observation` (coherente con el contrato actual).
- [ ] **Criterio de brecha:** si se exige aviso por falta de unidades/rangos, el caso **falla**
      porque el API no emite avisos.

## 7. Riesgo clínico

**Medio.** El texto cualitativo permite hacerse una idea general, pero la ausencia de cifras,
unidades y rangos impide valorar la gravedad, comparar con analíticas previas o aplicar reglas
clínicas. Sin un aviso, un consumidor podría tratar "glucemia elevada" como un dato estructurado
fiable cuando no lo es.
