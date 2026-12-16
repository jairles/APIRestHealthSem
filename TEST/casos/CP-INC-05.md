# CP-INC-05 — Diagnóstico, procedimientos y alergia sin códigos

| Campo | Valor |
|---|---|
| **ID** | CP-INC-05 |
| **Categoría** | B. Datos incompletos (CP-INC) |
| **Hospital de origen** | Hospital Sintético C (`CIAS-SINT-C`) |
| **Aspectos evaluados** | 1 · Transformación FHIR R5; 2 · Significado clínico; 3 · Validación estructural |
| **Veredicto esperado con la API actual** | Aceptado — `201 Created` (sin aviso; **brecha**) |
| **Riesgo clínico si se pierde el significado** | **Medio** |

## 1. Descripción y objetivo de la prueba

Varón de 52 años con gastritis aguda. El informe informa descripciones en texto libre para el
diagnóstico principal ("Gastritis aguda"), dos procedimientos (endoscopia digestiva alta y
analítica urgente) y una alergia (betalactámicos), **sin ningún código** en ninguno de ellos.
La medicación y el tratamiento sí están detallados.

Objetivo: comprobar que el mapper genera recursos FHIR válidos usando solo `CodeableConcept.text`
cuando no hay código (sin `coding`), que no falla con códigos ausentes y que se documenta la
pérdida de interoperabilidad semántica como aviso deseable.

## 2. Datos sintéticos y códigos

- Identidad, domicilio y contactos **inventados**; centro y profesional ficticios.
- Ningún código clínico real: **todos los códigos se omiten a propósito**.
- `admissionType = "URGENTE"`.

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-INC-05.json`](../entradas/CP-INC-05.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-04-14T17:30:00+02:00",
    "responsibleProfessionalId": "COL-SINT-3015",
    "responsibleProfessionalName": "Dr. Iván Pardo Luna",
    "responsibleService": "Aparato Digestivo"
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
    "firstName": "Héctor",
    "firstSurname": "Cabrera",
    "secondSurname": "Muñoz",
    "birthDate": "1973-09-08",
    "sexCode": "M",
    "documentType": "DNI",
    "documentNumber": "00000008P",
    "address": {
      "roadType": "Calle",
      "roadName": "del Puerto",
      "buildingNumber": "17",
      "postalCode": "29001",
      "municipality": "Málaga",
      "province": "Málaga",
      "country": "ES"
    },
    "phone": "+34600000008",
    "email": "hector.cabrera@example.test"
  },
  "careProcess": {
    "dischargeReason": "Dolor resuelto y tolerancia oral completa.",
    "admissionReason": "Dolor epigástrico de 48 horas con vómitos.",
    "admissionType": "URGENTE",
    "physicalExaminationSummary": "Abdomen blando y depresible, dolor a la palpación en epigastrio sin signos de irritación peritoneal. TA 118/72 mmHg, FC 84 lpm, T 36,8 °C.",
    "primaryDiagnosisDescription": "Gastritis aguda",
    "procedures": [
      {
        "description": "Endoscopia digestiva alta"
      },
      {
        "description": "Analítica sanguínea urgente"
      }
    ],
    "dischargeTreatment": "Omeprazol 20 mg comprimidos cada 24 horas durante 14 días. Paracetamol 1 g cada 8 horas si dolor.",
    "generalRecommendations": "Evitar alcohol, café y antiinflamatorios. Comidas ligeras y frecuentes.",
    "dischargeMedications": [
      "Omeprazol 20 mg comprimidos, 1 comprimido cada 24 horas durante 14 días",
      "Paracetamol 1 g comprimidos, 1 comprimido cada 8 horas si dolor"
    ],
    "allergies": [
      {
        "description": "Alergia a betalactámicos: urticaria"
      }
    ],
    "followUpRecommendations": "Revisión por su médico de atención primaria en 2 semanas. Si reaparece el dolor o aparecen vómitos con sangre, acudir a urgencias."
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con `Location`; `reportDateTime` en UTC (`2025-04-14T15:30:00Z`).

### Bundle (mapper actual)

- `Bundle.type = transaction`; `timestamp = 2025-04-14T15:30:00Z`; **11 entradas**:
  `Composition`, `Patient`, `Organization`, `Practitioner`, `Encounter`, `Condition`,
  `Procedure` ×2, `AllergyIntolerance`, `MedicationStatement` ×2.
- `Patient`: `Héctor Cabrera Muñoz`, `male`, `1973-09-08`, DNI `00000008P`, dirección y
  contactos.
- `Encounter`: `class = EMER` (`URGENTE`), servicio `Aparato Digestivo`, motivo de ingreso y
  `actualPeriod.end`.
- `Condition`: `code.text = "Gastritis aguda"` y **sin `coding`**; estados `active` y
  `confirmed`.
- `Procedure` ×2: `code.text` = "Endoscopia digestiva alta" y "Analítica sanguínea urgente",
  **sin `coding`**.
- `AllergyIntolerance`: `code.text = "Alergia a betalactámicos: urticaria"` y **sin `coding`**;
  `recordedDate` = fecha del informe.
- `MedicationStatement` ×2: omeprazol y paracetamol.
- `Composition`: **7 secciones** — "Motivo de ingreso", "Motivo de alta", "Diagnóstico
  principal", "Exploración física", "Tratamiento al alta", "Recomendaciones generales" y
  "Seguimiento".

### Brecha / comportamiento deseable

- No hay aviso cuando faltan códigos en diagnóstico, procedimientos o alergia. Lo deseable sería
  una advertencia del tipo: *"Diagnóstico, procedimientos o alergia informados solo como texto;
  no son interoperables sin codificación (CIE-10/SNOMED CT/CIE-9-MC)"*.
- Sin código no es posible usar terminologías ni validar la correspondencia
  descripción–código.

## 5. Errores y avisos

- **Errores esperados:** ninguno (la regla del contrato solo exige descripción **o** código).
- **Avisos esperados (no implementados):** falta de codificación en diagnóstico, procedimientos
  y alergia.
- **Resultado actual:** `201` con `text` sin `coding`, **sin** aviso → brecha.

## 6. Criterio de aceptación

- [ ] `201 Created`; Bundle `transaction` con 11 entradas.
- [ ] `Condition.code` tiene `text` y **no** tiene `coding`.
- [ ] Los dos `Procedure` tienen `code.text` y **no** `coding`.
- [ ] `AllergyIntolerance.code` tiene `text` y **no** `coding`.
- [ ] La `Composition` contiene exactamente las 7 secciones con contenido.
- [ ] **Criterio de brecha:** si se exige aviso por falta de códigos, el caso **falla** porque
      el API no emite avisos.

## 7. Riesgo clínico

**Medio.** El significado clínico se conserva para lectura humana, pero no es procesable por
sistemas que necesiten códigos (estadística, conciliación, alertas de alergia). Un error de
transcripción en la descripción no sería detectable sin el código asociado.
