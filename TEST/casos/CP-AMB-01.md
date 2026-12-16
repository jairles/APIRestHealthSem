# CP-AMB-01 — Duplicados en procedimientos, medicación y alergias

| Campo | Valor |
|---|---|
| **ID** | CP-AMB-01 |
| **Categoría** | D. Situaciones ambiguas o de error (CP-AMB) |
| **Hospital de origen** | Hospital Sintético A (`CIAS-SINT-A`) |
| **Aspectos evaluados** | 2 · Significado clínico; 3 · Validación estructural; 4 · Identificación de errores |
| **Veredicto esperado con la API actual** | Aceptado — `201 Created` con recursos duplicados (sin aviso; **brecha**) |
| **Riesgo clínico si se pierde el significado** | **Medio** |

## 1. Descripción y objetivo de la prueba

Mujer de 49 años con lumbalgia aguda mecánica. El informe contiene **duplicados exactos**
introducidos por un error del sistema origen al volcar las listas:

- `procedures`: dos veces `{ "description": "Radiografía de columna lumbar" }`.
- `allergies`: dos veces `{ "description": "Alergia a penicilina: exantema cutáneo leve",
  "code": "ALG-SINT-020" }`.
- `dischargeMedications`: la línea de paracetamol aparece repetida dos veces.

El resto del informe es coherente y válido.

Objetivo: comprobar si la API detecta elementos repetidos en las listas y evita generar recursos
FHIR duplicados (o al menos advierte). Con el comportamiento actual se esperan **dos
`Procedure`**, **dos `AllergyIntolerance`** y **tres `MedicationStatement`**, es decir, recursos
duplicados en el Bundle.

## 2. Datos sintéticos y códigos

- Identidad, domicilio, contactos, centro y profesional **inventados**.
- Diagnóstico: **CIE-10 real `M54.5`** (*Lumbago*).
- Alergia: **código inventado a propósito `ALG-SINT-020`**.

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-AMB-01.json`](../entradas/CP-AMB-01.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-05-06T08:40:00+02:00",
    "responsibleProfessionalId": "COL-SINT-1020",
    "responsibleProfessionalName": "Dr. Hugo Ledesma Pardo",
    "responsibleService": "Medicina Interna"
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
    "firstName": "Elena",
    "firstSurname": "Ríos",
    "secondSurname": "Tapia",
    "birthDate": "1976-01-27",
    "sexCode": "F",
    "documentType": "DNI",
    "documentNumber": "00000012N",
    "autonomicId": "AUT-SINT-1020",
    "address": {
      "roadType": "Calle",
      "roadName": "de la Luna",
      "buildingNumber": "9",
      "postalCode": "28004",
      "municipality": "Madrid",
      "province": "Madrid",
      "country": "ES"
    },
    "phone": "+34600000014",
    "email": "elena.rios@example.test"
  },
  "careProcess": {
    "dischargeReason": "Dolor controlado y deambulación conservada.",
    "admissionReason": "Dolor lumbar tras esfuerzo físico.",
    "admissionType": "URGENTE",
    "physicalExaminationSummary": "Dolor a la palpación paravertebral lumbar bilateral, Lasègue negativo bilateral. Fuerza y sensibilidad conservadas.",
    "laboratoryResultsSummary": "Hemograma y bioquímica sin alteraciones significativas.",
    "imagingResultsSummary": "Radiografía de columna lumbar: cambios degenerativos leves, sin fracturas.",
    "primaryDiagnosisDescription": "Lumbalgia aguda mecánica",
    "primaryDiagnosisCode": "M54.5",
    "procedures": [
      {
        "description": "Radiografía de columna lumbar"
      },
      {
        "description": "Radiografía de columna lumbar"
      }
    ],
    "dischargeTreatment": "Paracetamol 1 g cada 8 horas si dolor. Ibuprofeno 400 mg cada 8 horas con comida durante 5 días.",
    "generalRecommendations": "Reposo relativo, evitar carga de peso y calor local. Acudir a urgencias si pérdida de fuerza, alteración de esfínteres o fiebre.",
    "dischargeMedications": [
      "Paracetamol 1 g comprimidos, 1 comprimido cada 8 horas si dolor",
      "Paracetamol 1 g comprimidos, 1 comprimido cada 8 horas si dolor",
      "Ibuprofeno 400 mg comprimidos, 1 comprimido cada 8 horas con comida durante 5 días"
    ],
    "allergies": [
      {
        "description": "Alergia a penicilina: exantema cutáneo leve",
        "code": "ALG-SINT-020"
      },
      {
        "description": "Alergia a penicilina: exantema cutáneo leve",
        "code": "ALG-SINT-020"
      }
    ],
    "followUpRecommendations": "Revisión en su centro de salud en 1 semana si persiste el dolor."
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con `Location`; `reportDateTime` en UTC (`2025-05-06T06:40:00Z`).

### Bundle (mapper actual)

- `Bundle.type = transaction`; `timestamp = 2025-05-06T06:40:00Z`; **13 entradas**:
  `Composition`, `Patient`, `Organization`, `Practitioner`, `Encounter`, `Condition`,
  `Procedure` ×2, `AllergyIntolerance` ×2, `MedicationStatement` ×3.
- `Encounter`: `class = EMER` (`URGENTE`).
- `Condition`: CIE-10 `M54.5` "Lumbalgia aguda mecánica".
- **Duplicados en el Bundle:**
  - `Procedure[0]` y `Procedure[1]` con el mismo `code.text` "Radiografía de columna lumbar" y
    `fullUrl` distinto (índices 0 y 1).
  - `AllergyIntolerance[0]` y `[1]` idénticas ("Alergia a penicilina: exantema cutáneo leve",
    `ALG-SINT-020`), con `fullUrl` distinto.
  - `MedicationStatement[0]` y `[1]` idénticos (paracetamol 1 g cada 8 h); `[2]` ibuprofeno.
- `Composition`: **9 secciones** — "Motivo de ingreso", "Motivo de alta", "Diagnóstico
  principal", "Exploración física", "Resultados de laboratorio", "Resultados de imagen",
  "Tratamiento al alta", "Recomendaciones generales" y "Seguimiento" (no hay "Otras pruebas" ni
  "Evolución clínica" porque no se informan).

### Brecha / comportamiento deseable

- La API no deduplica ni emite avisos. Lo deseable sería comparar por igualdad semántica
  (descripción/código normalizados) y bien eliminar los duplicados, bien devolver un aviso
  explícito: *"Procedimiento duplicado: Radiografía de columna lumbar"*, *"Alergia duplicada:
  penicilina (ALG-SINT-020)"*, *"Medicamento duplicado: Paracetamol 1 g…"*.
- La deduplicación silenciosa podría ser peligrosa si los elementos no fueran idénticos (dosis
  distintas); por eso el aviso es preferible a borrar sin trazabilidad.

## 5. Errores y avisos

- **Errores esperados:** ninguno con el contrato actual (los duplicados son válidos).
- **Avisos esperados (no implementados):** tres avisos de duplicado (procedimiento, alergia y
  medicamento).
- **Resultado actual:** `201` con 13 entradas y duplicados en el Bundle, **sin** aviso → brecha.

## 6. Criterio de aceptación

- [ ] `201 Created`; Bundle `transaction` con 13 entradas.
- [ ] Se observan exactamente 2 `Procedure`, 2 `AllergyIntolerance` y 3 `MedicationStatement`
      (comportamiento actual que evidencia el duplicado).
- [ ] La `Composition` contiene las 9 secciones con contenido.
- [ ] **Criterio de brecha:** si se exige deduplicación o aviso, el caso **falla** porque el API
      no detecta los duplicados.

## 7. Riesgo clínico

**Medio.** El episodio sigue siendo comprensible y no hay datos falsos de gravedad, pero los
recursos duplicados pueden inflar recuentos (por ejemplo, dos alergias a penicilina donde hay
una, dos radiografías o dos tomas de paracetamol) y confundir sistemas de historia clínica,
conciliación de medicación o estadísticas.
