# CP-HOS-02 — Hospital B: fecha local no ISO y CIE-10 sin punto (`J189`)

| Campo | Valor |
|---|---|
| **ID** | CP-HOS-02 |
| **Categoría** | C. Orígenes diferentes (CP-HOS) |
| **Hospital de origen** | Hospital Sintético B (`CIAS-SINT-B`) |
| **Aspectos evaluados** | 3 · Validación estructural; 4 · Identificación de errores; 5 · Utilidad de la interfaz |
| **Veredicto esperado con la API actual** | **Rechazado** — `400 Bad Request` (error por defecto de Spring, **no** `problem+json`) |
| **Riesgo clínico si se pierde el significado** | **Bajo** |

## 1. Descripción y objetivo de la prueba

Mujer de 34 años con neumonía adquirida en la comunidad atendida en el Hospital B. El sistema
origen del hospital exporta el texto clínico en **catalán**, la fecha del informe en formato
local **`12/06/2025 10:30`** (dd/MM/yyyy HH:mm, sin zona horaria) y el código CIE-10 sin punto
decimal (`J189`).

Objetivo: evaluar el comportamiento del API ante un origen con **formato de fecha distinto** al
contrato. La API no debe adivinar si `12/06/2025` es 12 de junio o 6 de diciembre (ambiguo entre
formatos español y anglosajón); debe rechazar la petición. Además se documenta que el formato de
código `J189` (sin punto) tampoco se normaliza si la fecha se corrigiera.

## 2. Datos sintéticos y códigos

- Identidad, domicilio, contactos, centro y profesional **inventados**.
- Diagnóstico previsto: **CIE-10 real `J18.9`** (neumonía no especificada), informado como
  `J189` (formato sin punto).
- Sin códigos de procedimiento. Alergia solo con descripción.

## 3. Entrada completa (JSON)

Fichero ejecutable: [`TEST/entradas/CP-HOS-02.json`](../entradas/CP-HOS-02.json)

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "12/06/2025 10:30",
    "responsibleProfessionalId": "COL-SINT-2002",
    "responsibleProfessionalName": "Dra. Marta Soler Grau",
    "responsibleService": "Urgències"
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
    "firstName": "Laia",
    "firstSurname": "Pujol",
    "secondSurname": "Vidal",
    "birthDate": "1991-03-05",
    "sexCode": "F",
    "documentType": "DNI",
    "documentNumber": "00000010X",
    "address": {
      "roadType": "Carrer",
      "roadName": "de la Lluna",
      "buildingNumber": "4",
      "postalCode": "08001",
      "municipality": "Barcelona",
      "province": "Barcelona",
      "country": "ES"
    },
    "phone": "+34600000010",
    "email": "laia.pujol@example.test"
  },
  "careProcess": {
    "dischargeReason": "Millora clínica, afebril i tolerància oral correcta.",
    "admissionReason": "Febre de 39 °C, tos productiva i dolor toràcic dret de 72 hores.",
    "admissionType": "URGENT",
    "physicalExaminationSummary": "TA 118/72 mmHg, FC 92 bpm, T 38,1 °C, SatO2 95 %. Auscultació pulmonar amb crepitants a la base dreta.",
    "laboratoryResultsSummary": "Leucòcits 14.100/µL, PCR 76 mg/L, creatinina 0,8 mg/dL.",
    "imagingResultsSummary": "Radiografia de tòrax: consolidació al lòbul inferior dret.",
    "otherTestsSummary": "ECG en ritme sinusal sense alteracions.",
    "clinicalEvolution": "Ingrés a Pneumologia. Tractament amb levofloxacina i oxigenoteràpia. Evolució favorable. Alta al quart dia.",
    "primaryDiagnosisDescription": "Pneumònia adquirida a la comunitat",
    "primaryDiagnosisCode": "J189",
    "procedures": [
      {
        "description": "Radiografia de tòrax"
      }
    ],
    "dischargeTreatment": "Levofloxacina 500 mg cada 24 hores durant 5 dies. Paracetamol 1 g cada 8 hores si febre.",
    "generalRecommendations": "Repòs relatiu, hidratació abundant i evitar el tabac. Tornar a urgències si empitjora la dispnea o persisteix la febre.",
    "dischargeMedications": [
      "Levofloxacina 500 mg comprimits, 1 comprimit cada 24 hores durant 5 dies",
      "Paracetamol 1 g comprimits, 1 comprimit cada 8 hores si febre"
    ],
    "allergies": [
      {
        "description": "Al·lèrgia a la penicil·lina: erupció cutània"
      }
    ],
    "followUpRecommendations": "Revisió pel metge de capçalera en 7 dies. Radiografia de control en 4 setmanes."
  }
}
```

## 4. Resultado esperado en FHIR R5

- **No se genera Bundle FHIR** ni se llama al cliente FHIR: la deserialización de
  `document.reportDateTime` (`OffsetDateTime`) falla antes de la validación.

### Respuesta del API

- `400 Bad Request` con el cuerpo de error por defecto de Spring Boot, **sin**
  `application/problem+json`, sin campo señalado y sin detalle en español del formato esperado.
- Si se corrigiera solo la fecha a ISO-8601, el informe sería aceptado y el `Condition` llevaría
  `code = "J189"` literal bajo el sistema CIE-10 (`http://hl7.org/fhir/sid/icd-10`), sin
  normalizar a `J18.9` (el contrato no incluye normalización de códigos).

### Brecha / comportamiento deseable

- Lo deseable sería `400 application/problem+json` con un error del tipo *"`document.reportDateTime`:
  formato de fecha no soportado; se espera ISO-8601 con offset (por ejemplo
  `2025-06-12T10:30:00+02:00`)"*.
- Para el código `J189`, deseable: normalización a `J18.9` o aviso de formato inusual.

## 5. Errores y avisos

- **Errores esperados:** rechazo `400` por fecha no ISO (no existe regla de negocio que valide
  el formato del texto; lo detecta Jackson).
- **Errores actuales:** cuerpo no RFC 9457 y sin identificación del campo.
- **Avisos esperados:** ninguno (la petición se rechaza).

## 6. Criterio de aceptación

- [ ] `400 Bad Request` ante `"reportDateTime": "12/06/2025 10:30"`.
- [ ] No se crea informe ni se genera Bundle (la fecha ambigua no se interpreta).
- [ ] **Criterio de calidad (hoy falla):** error `application/problem+json` que identifique
      `document.reportDateTime` y el formato ISO-8601 esperado.
- [ ] Documentado que `J189` no se normaliza si se supera la validación de fecha.

## 7. Riesgo clínico

**Bajo.** El rechazo evita una interpretación errónea de la fecha (por ejemplo, leer el 12 de
junio como 6 de diciembre). El riesgo es de integración: el Hospital B no puede enviar informes
sin transformar antes sus fechas y la respuesta de error no le orienta adecuadamente.
