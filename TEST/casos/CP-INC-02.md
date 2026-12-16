# CP-INC-02 — Informe mínimo: solo campos obligatorios

| Campo | Valor |
|---|---|
| **ID** | CP-INC-02 |
| **Categoría** | B. Datos incompletos (CP-INC) |
| **Hospital de origen** | Hospital Sintético A (`CIAS-SINT-A`) |
| **Aspectos evaluados** | 1 · Transformación FHIR R5; 2 · Significado clínico; 3 · Validación estructural; 5 · Utilidad de la interfaz |
| **Veredicto esperado con la API actual** | Aceptado — `201 Created` |
| **Riesgo clínico si se pierde el significado** | **Bajo** |

## 1. Descripción y objetivo de la prueba

Informe válido pero mínimo: una mujer de 47 años con síndrome febril autolimitado. Solo se
informan los campos obligatorios del contrato; faltan todos los opcionales: segundo apellido,
código autonómico, dirección, teléfono y correo de la paciente y del centro, exploración,
analítica, imagen, otras pruebas, evolución, código de diagnóstico, procedimientos, tratamiento,
recomendaciones, medicación, alergias y seguimiento.

Objetivo: comprobar que la API acepta un informe mínimo, que el mapper no falla con listas y
objetos opcionales ausentes y que el Bundle resultante contiene únicamente los recursos y
secciones justificados por los datos informados (sin secciones narrativas vacías).

## 2. Datos sintéticos y códigos

- Identidad y contactos **inventados**; centro y profesional ficticios.
- No se informa ningún código diagnóstico, de procedimiento ni de alergia.
- `admissionType = "INGRESO"` para ejercitar la clase de encuentro hospitalario.

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-INC-02.json`](../entradas/CP-INC-02.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-05-12T09:00:00+02:00",
    "responsibleProfessionalId": "COL-SINT-1010",
    "responsibleProfessionalName": "Dra. Paula Gil Rivas",
    "responsibleService": "Medicina Interna"
  },
  "issuingInstitution": {
    "ciasCode": "CIAS-SINT-A",
    "centerName": "Hospital Sintético A"
  },
  "patient": {
    "firstName": "Sofía",
    "firstSurname": "Márquez",
    "birthDate": "1978-11-03",
    "sexCode": "F",
    "documentType": "DNI",
    "documentNumber": "00000005M"
  },
  "careProcess": {
    "dischargeReason": "Estabilidad clínica y tolerancia oral adecuada.",
    "admissionReason": "Síndrome febril sin focalidad.",
    "admissionType": "INGRESO",
    "primaryDiagnosisDescription": "Síndrome febril autolimitado"
  }
}
```

## 4. Resultado esperado en FHIR R5

### Respuesta del API

- `201 Created` con `Location`; `reportDateTime` en UTC (`2025-05-12T07:00:00Z`); las listas
  ausentes se devuelven como `[]` (`procedures`, `dischargeMedications`, `allergies`).

### Bundle (mapper actual)

- `Bundle.type = transaction`; `timestamp = 2025-05-12T07:00:00Z`; **6 entradas**:

| # | Recurso | `request` |
|---|---|---|
| 0 | `Composition` | `POST Composition` |
| 1 | `Patient` | `PUT Patient?identifier=https://healthsem.example/fhir/sid/document-type\|00000005M` |
| 2 | `Organization` | `PUT Organization?identifier=https://healthsem.example/fhir/sid/cias\|CIAS-SINT-A` |
| 3 | `Practitioner` | `PUT Practitioner?identifier=https://healthsem.example/fhir/sid/professional-id\|COL-SINT-1010` |
| 4 | `Encounter` | `POST Encounter` |
| 5 | `Condition` | `POST Condition` |

- `Patient`: `Sofía Márquez`, `female`, `1978-11-03`, DNI `00000005M`; sin segundo apellido, sin
  `autonomicId`, sin dirección y sin `telecom`.
- `Organization`: `Hospital Sintético A`, `CIAS-SINT-A`; `contact` sin dirección ni `telecom`.
- `Practitioner`: `Dra. Paula Gil Rivas`, `COL-SINT-1010`, servicio `Medicina Interna`.
- `Encounter`: `status = completed`; `class` = `IMP` (*inpatient encounter*) porque
  `admissionType` contiene `INGRES`; `reason` con el motivo de ingreso; `serviceType.text =
  "Medicina Interna"`; `actualPeriod.end` = fecha del informe.
- `Condition`: `clinicalStatus = active`, `verificationStatus = confirmed`; `code` con
  **`text = "Síndrome febril autolimitado"` y sin `coding`**; `subject` y `encounter`.
- **No se generan** `Procedure`, `AllergyIntolerance` ni `MedicationStatement`.
- `Composition`: `status = final`, LOINC `18842-5`, fecha, título, `author` Practitioner,
  `custodian` Organization, `encounter` y **solo 3 secciones**: "Motivo de ingreso", "Motivo de
  alta" y "Diagnóstico principal". No deben aparecer secciones vacías para exploración,
  laboratorio, imagen, otras pruebas, evolución, tratamiento, recomendaciones generales ni
  seguimiento.

### Brecha / comportamiento deseable

- No hay aviso por falta de datos opcionales de contacto ni por diagnóstico sin código; con la
  API actual la respuesta es `201` sin advertencias.
- Las secciones opcionales vacías se omiten correctamente, lo que demuestra que el mapper no
  inventa contenido.

## 5. Errores y avisos

- **Errores esperados:** ninguno.
- **Avisos esperados:** ninguno con la API actual. Deseable (no implementado): aviso de informe
  mínimo sin datos de contacto ni diagnóstico codificado.

## 6. Criterio de aceptación

- [ ] `201 Created`; el cuerpo devuelve `[]` en las tres listas ausentes.
- [ ] Bundle `transaction` con exactamente 6 recursos en el orden esperado.
- [ ] `Encounter.class` contiene `IMP`.
- [ ] `Condition.code` solo tiene `text` (sin `coding`).
- [ ] `Composition.section` tiene únicamente las 3 secciones con contenido y con esos títulos.
- [ ] No hay `Procedure`, `AllergyIntolerance` ni `MedicationStatement`.

## 7. Riesgo clínico

**Bajo.** Al tratarse de datos mínimos ya incompletos en origen, no hay pérdida adicional de
significado imputable a la transformación: se conserva todo lo informado. El riesgo aparece si el
cliente interpreta el `201` como un informe clínicamente completo; un aviso ayudaría a evitarlo.
