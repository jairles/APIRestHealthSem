# CP-AMB-05 — Códigos inexistentes, caracteres especiales y mensaje JSON mal formado

| Campo | Valor |
|---|---|
| **ID** | CP-AMB-05 |
| **Categoría** | D. Situaciones ambiguas o de error (CP-AMB) |
| **Hospital de origen** | Hospital Sintético B (`CIAS-SINT-B`) |
| **Aspectos evaluados** | 1 · Transformación FHIR R5; 2 · Significado clínico; 3 · Validación estructural; 4 · Identificación de errores; 5 · Utilidad de la interfaz |
| **Veredicto esperado con la API actual** | Payload JSON válido: **aceptado `201` sin validación de códigos** (brecha). Payload mal formado: **rechazado `400` por defecto de Spring (no `problem+json`)** |
| **Riesgo clínico si se pierde el significado** | **Medio** |

## 1. Descripción y objetivo de la prueba

Mujer de 55 años con apendicitis aguda no complicada. El payload válido combina tres problemas:

1. **Códigos inexistentes o malformados**:
   - diagnóstico: `Z99.999` (intencionadamente inexistente; CIE-10 no tiene ese código con esa
     forma);
   - procedimiento: `XX-??` (malformado, caracteres no válidos);
   - alergia: `ALG-NO-EXISTE` (código inexistente en el catálogo local).
2. **Caracteres especiales** en todos los textos: `<script>alert('xss')</script>`, `<b>`,
   `</b>`, `&`, `&amp;` literal, comillas dobles y simples, `¿¡`, `€` y emoji `😊`. Se
   incluyen para comprobar el escapado XML de las narraciones y que el JSON/UTF-8 no se rompe.
3. **Variante con el mensaje JSON mal formado**: una coma final sobrante y llaves sin cerrar en
   `CP-AMB-05-malformado.payload.txt`.

Objetivo: comprobar que (a) el mapper no falla con caracteres especiales y escapa correctamente
`&`, `<` y `>` en el XHTML de `Composition.section.text.div`; (b) los códigos inválidos se
aceptan sin advertencia (limitación actual); (c) un JSON mal formado se rechaza con `400` pero
sin el contrato RFC 9457.

## 2. Datos sintéticos y códigos

- Identidad, domicilio, contactos, centro y profesional **inventados**.
- Códigos **inventados a propósito**: `Z99.999` (inexistente), `XX-??` (malformado) y
  `ALG-NO-EXISTE` (inexistente).
- Los caracteres especiales son datos de prueba, no contenido clínico real (el texto que rodea
  al `<script>` es sintético).

## 3. Entrada completa (JSON)

Payload válido: [`TEST/entradas/CP-AMB-05.json`](../entradas/CP-AMB-05.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-08-19T09:30:00+02:00",
    "responsibleProfessionalId": "COL-SINT-2024",
    "responsibleProfessionalName": "Dra. M.ª José Peña Núñez",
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
    "firstName": "Raquel",
    "firstSurname": "Sáez",
    "secondSurname": "Pons",
    "birthDate": "1970-02-02",
    "sexCode": "F",
    "documentType": "DNI",
    "documentNumber": "00000015S",
    "address": {
      "roadType": "Carrer",
      "roadName": "del Pi",
      "buildingNumber": "6",
      "postalCode": "08001",
      "municipality": "Barcelona",
      "province": "Barcelona",
      "country": "ES"
    },
    "phone": "+34600000017",
    "email": "raquel.saez@example.test"
  },
  "careProcess": {
    "dischargeReason": "Mejoría clínica; observación con caracteres especiales: áéíóú ñ ¿¡ < > & \" ' 😊",
    "admissionReason": "Dolor abdominal difuso y fiebre; texto con <script>alert('xss')</script> & \"comillas\" y símbolo € / 😊",
    "admissionType": "URGENTE",
    "physicalExaminationSummary": "Abdomen doloroso de forma difusa; sin signos de peritonismo. TA 110/70 mmHg.",
    "laboratoryResultsSummary": "Leucocitos 16.300/µL, PCR 120 mg/L; <b>hallazgo</b> & &amp; literal.",
    "imagingResultsSummary": "TC abdominal: apendicitis aguda no complicada.",
    "clinicalEvolution": "Ingreso para cirugía. Apendicectomía laparoscópica. Evolución favorable. Alta al segundo día. Comentario: paciente refiere \"mejor\" & sin dolor.",
    "primaryDiagnosisDescription": "Apendicitis aguda no complicada <confirmada por TC> & anatomía patológica",
    "primaryDiagnosisCode": "Z99.999",
    "procedures": [
      {
        "description": "Apendicectomía laparoscópica & lavado",
        "code": "XX-??"
      }
    ],
    "dischargeTreatment": "Paracetamol 1 g cada 8 horas si dolor; control de herida.",
    "generalRecommendations": "Vigilar signos de infección: fiebre > 38 °C, enrojecimiento o supuración; evitar esfuerzos.",
    "dischargeMedications": [
      "Paracetamol 1 g comprimidos, 1 comprimido cada 8 horas si dolor"
    ],
    "allergies": [
      {
        "description": "Alergia a látex: dermatitis de contacto",
        "code": "ALG-NO-EXISTE"
      }
    ],
    "followUpRecommendations": "Revisión en consulta de Cirugía en 7 días. <seguimiento> & control."
  }
}
```

Variante mal formada (no es JSON válido):
[`TEST/entradas/CP-AMB-05-malformado.payload.txt`](../entradas/CP-AMB-05-malformado.payload.txt)

```text
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2025-08-19T09:30:00+02:00",
    "responsibleProfessionalId": "COL-SINT-2024",
    "responsibleProfessionalName": "Dra. M.ª José Peña Núñez",
    "responsibleService": "Medicina Interna",
  },
  "issuingInstitution": {
    "ciasCode": "CIAS-SINT-B",
    "centerName": "Hospital Sintético B"
  },
  "patient": {
    "firstName": "Raquel",
    "firstSurname": "Sáez",
    "birthDate": "1970-02-02",
    "sexCode": "F",
    "documentType": "DNI",
    "documentNumber": "00000015S"
  },
  "careProcess": {
    "dischargeReason": "Mejoría clínica",
    "admissionReason": "Dolor abdominal",
    "admissionType": "URGENTE",
    "primaryDiagnosisDescription": "Apendicitis aguda"
```

## 4. Resultado esperado en FHIR R5

### Payload válido

- Respuesta `201 Created` con `Location`; `reportDateTime` en UTC (`2025-08-19T07:30:00Z`).
- `Bundle.type = transaction`; `timestamp = 2025-08-19T07:30:00Z`; **9 entradas**:
  `Composition`, `Patient`, `Organization`, `Practitioner`, `Encounter`, `Condition`,
  `Procedure`, `AllergyIntolerance`, `MedicationStatement`.
- `Patient`: `Raquel Sáez Pons`, `female`, `1970-02-02`, DNI `00000015S`, dirección de
  Barcelona y contactos; el nombre del profesional incluye `M.ª José Peña Núñez` y se conserva.
- `Encounter`: `class = EMER` (`URGENTE`).
- `Condition`: `code.text = "Apendicitis aguda no complicada <confirmada por TC> & anatomía
  patológica"` y `code.coding = { system: "http://hl7.org/fhir/sid/icd-10", code: "Z99.999",
  display: <mismo texto> }` — se acepta un código inexistente como CIE-10.
- `Procedure`: `code.coding = { system: "http://hl7.org/fhir/sid/icd-10", code: "XX-??",
  display: "Apendicectomía laparoscópica & lavado" }` — código malformado aceptado.
- `AllergyIntolerance`: `code.coding = { system: "https://healthsem.example/fhir/sid/allergy-code",
  code: "ALG-NO-EXISTE", display: "Alergia a látex: dermatitis de contacto" }`.
- `MedicationStatement`: paracetamol 1 g/8 h.
- `Composition`: **10 secciones**; el escapado XHTML debe producir, por ejemplo:
  - `<script>alert('xss')</script>` → `&lt;script&gt;alert('xss')&lt;/script&gt;`
  - `&` → `&amp;` · `<b>hallazgo</b>` → `&lt;b&gt;hallazgo&lt;/b&gt;`
  - `&amp; literal` → `&amp;amp; literal`
  - `> 38 °C` → `&gt; 38 °C`
  - Las comillas (`"`), `¿¡`, `€` y `😊` permanecen tal cual dentro del `<p>` (no se escapan
    comillas porque no son necesarias en el contenido del elemento).

### Variante JSON mal formado

- `400 Bad Request` con el cuerpo de error por defecto de Spring Boot (sin
  `application/problem+json`, sin campo ni línea/columna en la respuesta). No se crea informe ni
  Bundle.

### Brecha / comportamiento deseable

- Lo deseable sería validar el formato y la existencia de códigos: avisar o rechazar `Z99.999`
  (no es un CIE-10 válido), `XX-??` (formato inválido) y `ALG-NO-EXISTE` (código no
  registrado).
- El escapado XHTML funciona para `&`, `<` y `>`; conviene verificar también que el validador
  FHIR del servidor receptor acepte el `div`. Si se quisiera evitar cualquier inyección en
  atributos, habría que escapar comillas, aunque el texto se inserta en contenido de `<p>`.
- Para el JSON mal formado, lo deseable sería `400 application/problem+json` con un mensaje
  comprensible (por ejemplo, "JSON mal formado en la posición …").

## 5. Errores y avisos

- **Payload válido:**
  - errores esperados: ninguno (el contrato no valida códigos);
  - avisos esperados (no implementados): código de diagnóstico inexistente/malformado, código
    de procedimiento malformado y código de alergia inexistente;
  - resultado actual: `201` con los tres códigos aceptados y el texto escapado → brecha de
    validación de códigos.
- **Variante mal formada:**
  - error esperado: rechazo `400`;
  - carencia actual: cuerpo no RFC 9457 ni detalle del error de sintaxis.

## 6. Criterio de aceptación

- [ ] Payload válido: `201 Created`; Bundle `transaction` con 9 entradas.
- [ ] El JSON se procesa sin errores con todos los caracteres especiales y UTF-8 (acentos,
      `€`, `😊`).
- [ ] `Composition.section.text.div` escapa `&`, `<` y `>` (`&amp;`, `&lt;`, `&gt;`), de modo
      que `<script>` no aparece como etiqueta en el XHTML.
- [ ] Los códigos `Z99.999`, `XX-??` y `ALG-NO-EXISTE` se conservan en el Bundle (comportamiento
      actual) y se documenta que **no** hay validación de códigos.
- [ ] Variante mal formada: `400 Bad Request`, sin Bundle ni llamada FHIR.
- [ ] **Criterio de brecha:** si se exige aviso/rechazo por códigos inválidos o error
      `problem+json` para el JSON mal formado, el caso **falla**.

## 7. Riesgo clínico

**Medio.** El contenido clínico del payload válido se conserva y el escapado evita ejecución de
HTML/script en el narrativo. El peligro está en que códigos inexistentes o malformados se
integren como si fueran válidos en el sistema receptor (clasificación errónea, rechazo posterior
del servidor FHIR o pérdida del episodio en consultas por código). En la variante mal formada el
rechazo protege los datos, pero el error opaco dificulta la corrección por el sistema origen.
