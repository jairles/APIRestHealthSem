# Corpus de pruebas sintéticas — API de informes de alta hospitalaria (FHIR R5)

Este directorio contiene el corpus documental de **20 casos de prueba** para evaluar la API REST de
informes de alta (`/api/v1/discharge-reports`): su transformación a un `Bundle` FHIR R5, la
conservación del significado clínico, la validación estructural, la identificación de errores y la
utilidad de la interfaz para el sistema origen.

> **Datos 100 % sintéticos.** Pacientes, profesionales, centros, direcciones, teléfonos, correos y
> documentos son inventados. Los códigos clínicos reales se usan únicamente como referencia de
> formato; los códigos locales o deliberadamente inválidos están marcados como inventados en cada
> ficha. No se incluye ningún dato real de paciente.

## 1. Alcance y decisiones del corpus

- **Contrato evaluado:** el contrato JSON anidado actual (`document`, `issuingInstitution`,
  `patient`, `careProcess`), con el mapeo implementado en `FhirBundleMapper` y el envío al servidor
  FHIR bajo el perfil `fhir`. El perfil por defecto (en memoria) es el funcional para el CRUD.
- **Expectativa híbrida:** cada caso distingue entre:
  1. el **comportamiento actual** verificable de la API (código HTTP, `problem+json`, Bundle
     generado por el mapper), y
  2. la **brecha o comportamiento deseable** cuando el contrato actual no permite conservar el
     significado, validar un dato o emitir un aviso.
- **Los avisos no están implementados** en la API actual: no existe un canal de advertencias. Por
  eso, cuando un caso válido debería generar un aviso, la API responde `201 Created` sin aviso y se
  documenta como **brecha**. Esto no se presenta como un acierto de la API.
- **Categoría C (CP-HOS):** evalúa orígenes distintos manteniendo el **mismo contrato JSON** y
  variando el contenido (idioma, formato de fecha, terminología, código local). No se simulan
  formatos de mensaje alternativos como XML o HL7.
- **Entrega documental:** el corpus vive en `TEST/` y no modifica ni sustituye la suite
  `src/test/`. Las entradas son ejecutables manualmente contra la API.

## 2. Estructura de `TEST/`

```text
TEST/
├── README.md              Este documento: propósito, convenciones y uso.
├── resumen.md             Tabla resumen de los 20 casos, variantes y resultados globales.
├── matriz-cobertura.md    Matriz aspecto evaluado × categoría, con trazabilidad de casos.
├── entradas/              23 JSON de entrada + 1 payload de texto mal formado a propósito.
└── casos/                 20 fichas de caso en Markdown (CP-COM, CP-INC, CP-HOS y CP-AMB).
```

- **20 payloads principales:** uno por caso (`CP-COM-01.json` … `CP-AMB-05.json`).
- **4 variantes adicionales:**
  - `CP-INC-03-reportdatetime-sin-offset.json`
  - `CP-AMB-04-informe-futuro.json`
  - `CP-AMB-04-fecha-invalida.json`
  - `CP-AMB-05-malformado.payload.txt` (no es JSON válido por diseño).

## 3. Categorías

| Categoría | Prefijo | Casos | Qué evalúa |
|---|---|---|---|
| **A. Datos completos** | `CP-COM` | 01–05 | Informes con todos los datos y recursos esperados; transformación y conservación del significado. |
| **B. Datos incompletos** | `CP-INC` | 01–05 | Campos obligatorios ausentes, informe mínimo válido, fechas parciales, ausencia de unidades o códigos. |
| **C. Orígenes diferentes** | `CP-HOS` | 01–05 | Mismo contrato con hospitales, idiomas, fechas y sistemas de codificación distintos (CIE-10, SNOMED CT, LOINC, códigos locales). |
| **D. Situaciones ambiguas o de error** | `CP-AMB` | 01–05 | Duplicados, contradicciones, unidades incompatibles, fechas imposibles, códigos inexistentes, caracteres especiales y JSON mal formado. |

Hospitales ficticios usados: **Hospital Sintético A** (`CIAS-SINT-A`), **Hospital Sintético B**
(`CIAS-SINT-B`) y **Hospital Sintético C** (`CIAS-SINT-C`).

## 4. Aspectos evaluados

Cada ficha indica qué aspectos ejercita (numerados del 1 al 5). La matriz de cobertura está en
[`matriz-cobertura.md`](matriz-cobertura.md).

1. **Transformación FHIR R5:** generación del `Bundle` `transaction`, recursos, `fullUrl`, `request`
   condicional/POST y referencias internas.
2. **Conservación del significado clínico:** que diagnóstico, procedimiento, alergia, medicación,
   evolución, valores y unidades no se pierdan ni se corrompan.
3. **Validación estructural:** campos obligatorios, formatos de fecha, tipos, listas, reglas
   cruzadas y secciones vacías.
4. **Identificación de errores:** rechazo explícito de payloads inválidos, mensajes por campo y
   distinción entre reglas de negocio y errores de deserialización.
5. **Utilidad de la interfaz:** respuesta `201`/`Location`, errores RFC 9457
   (`application/problem+json`) y capacidad del cliente para saber qué corregir.

## 5. Contenido de cada ficha

Cada archivo de `TEST/casos/` contiene los apartados solicitados:

1. Descripción y objetivo de la prueba.
2. Datos sintéticos y códigos utilizados (marcando los inventados a propósito).
3. Entrada completa en JSON (y variantes, si las hay), copiada exactamente desde `TEST/entradas/`.
4. Resultado esperado en FHIR R5: respuesta del API, Bundle esperado con el mapper actual y
   brecha/comportamiento deseable.
5. Errores y avisos esperados con el mensaje exacto cuando aplica.
6. Criterio de aceptación verificable.
7. Riesgo clínico si se pierde el significado (bajo, medio o alto).

La cabecera de cada ficha resume ID, categoría, hospital de origen, aspectos evaluados, veredicto
esperado con la API actual y riesgo.

## 6. Cómo interpretar los veredictos

- **Aceptado sin incidencia:** el comportamiento actual cumple lo esperado y el Bundle conserva el
  significado sin carencias relevantes para el alcance del caso.
- **Aceptado con brecha (sin aviso):** la API responde `201 Created` y el Bundle es sintácticamente
  válido, pero no cumple una expectativa deseable (avisar de datos no estructurados, validar
  códigos, detectar contradicciones o corregir un sistema de codificación). El criterio de
  aceptación de brecha **falla** con la API actual.
- **Rechazado correctamente:** la API devuelve `400 Bad Request` y no crea informe ni envía Bundle.
  Si el error es `application/problem+json` con mensaje por campo, la experiencia de cliente es
  correcta; si es el `400` por defecto de Spring, el rechazo es correcto pero la presentación del
  error es insuficiente (brecha conocida).
- **Fallo semántico:** el caso puede devolver `201` y superar la validación estructural, pero el
  Bundle resultante es clínicamente engañoso. Es el caso de `CP-HOS-03` (códigos SNOMED CT
  etiquetados como CIE-10), marcado con riesgo alto.

### Riesgo clínico

- **Bajo:** no hay pérdida de información clínica relevante o el payload se rechaza antes de
  procesarse.
- **Medio:** el contenido narrativo permite entender el episodio, pero se pierde estructura,
  interoperabilidad o capacidad de validación automática.
- **Alto:** el Bundle puede contener información clínica incorrecta o engañosa (sistema de
  codificación equivocado, contradicciones, valores fisiológicamente imposibles) sin aviso.

## 7. Datos sintéticos y códigos

- **Identificadores:** documentos de ejemplo como `00000000T`, pasaportes `SINT-P-…`/`SYN-P-…`,
  colegiados `COL-SINT-…`, autonómicos `AUT-SINT-…` y CIAS `CIAS-SINT-A/B/C`.
- **Contactos:** dominios reservados `.example`/`.test` y teléfonos ficticios de la serie
  `+346000000xx` / `+349xx00000x`.
- **Códigos reales usados como referencia:** CIE-10 `J18.9`, `K80.0`, `I50.0`, `E10.1`, `S72.0`,
  `I26.9`, `D50.9`, `M54.5`, `E11.9`, `A41.9`, `I20.8`; SNOMED CT `74400008` y `80146002`; LOINC
  `2345-7`, `2160-0`, `2951-2`, `2823-3` y `4544-3`.
- **Códigos inventados a propósito:** `ALG-SINT-001` a `ALG-SINT-021` (catálogo local de alergias),
  `HOSP-C-DX-042`, `HOSP-C-PROC-007`, `HOSP-C-ALG-003` (catálogo local ficticio del Hospital C),
  `Z99.999`, `XX-??` y `ALG-NO-EXISTE` (inválidos o inexistentes para la prueba).
- No se debe incorporar a este corpus ningún dato real de paciente ni credenciales.

## 8. Reproducción local (orientativa)

La API escucha por defecto en el puerto **8082** (`server.port` en `application.yml`).

```powershell
# Perfil por defecto (en memoria): permite observar 201 y errores de validación.
.\mvnw.cmd spring-boot:run

# En otra terminal (PowerShell):
$body = Get-Content .\TEST\entradas\CP-COM-01.json -Raw -Encoding UTF8
Invoke-WebRequest -Method Post `
  -Uri http://localhost:8082/api/v1/discharge-reports `
  -ContentType 'application/json; charset=utf-8' -Body $body
```

Para observar el `Bundle` generado con el mapper hay que usar el perfil FHIR:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=fhir"
```

Bajo el perfil `fhir`, el `POST` mapea y envía el Bundle a `app.fhir.server-url`
(`http://localhost:8081/fhir` por defecto). Sin un servidor FHIR levantado, la petición termina en
`503` después de mapear; el Bundle completo se registra en `DEBUG` en `logs/healthsem-api.log`
(ignorado por git). En ese perfil `GET`/`PUT`/`DELETE` no tienen lógica implementada; el corpus se
centra en el `POST` y en el Bundle. Para validar la transformación sin servidor FHIR real pueden
usarse los tests de `src/test` y el log, sin necesidad de escribir tests nuevos en `src/test`.

Las respuestas esperadas de cada caso están descritas contra el mapper actual; los mensajes de
validación reproducidos en las fichas son los textos exactos del contrato.

## 9. Resultados globales del corpus

- **20 casos principales:** 16 aceptados con `201 Created` y 4 rechazados con `400 Bad Request`.
  - De los 16 aceptados, **7 no tienen incidencias** y **9 se aceptan con una brecha** (aviso
    deseable no implementado o pérdida semántica).
- **4 variantes adicionales:** todas se rechazan con `400` (una de ellas con `problem+json`
  correcto; tres con el `400` por defecto de Spring).
- **Riesgo clínico:** 5 casos de riesgo bajo, 12 de riesgo medio y 3 de riesgo alto
  (`CP-HOS-03`, `CP-AMB-02`, `CP-AMB-03`).

El detalle está en [`resumen.md`](resumen.md) y la cobertura de aspectos en
[`matriz-cobertura.md`](matriz-cobertura.md).

## 10. Limitaciones conocidas del contrato actual

- Solo se acepta **JSON**; no hay soporte XML.
- No existen campos estructurados para observaciones, unidades, rangos de referencia ni
  constantes: todo queda como texto narrativo en `Composition.section`. No se generan `Observation`
  ni `DiagnosticReport`.
- Diagnóstico y procedimientos se etiquetan siempre con CIE-10; no se puede declarar SNOMED CT,
  LOINC ni un sistema local. Las alergias usan un sistema local de HealthSem.
- Solo hay un diagnóstico principal; no hay diagnóstico secundario estructurado.
- No hay validación de existencia/formato de códigos, deduplicación, coherencia código-texto,
  sexo-narrativa, tipo de ingreso-narrativa, unidades ni rangos fisiológicos.
- No hay canal de avisos: los casos válidos con carencias devuelven `201` sin advertencias.
- Errores de deserialización (JSON mal formado, fechas no ISO o inexistentes, enums
  desconocidos) usan el `400` por defecto de Spring, no `application/problem+json` con campo.
- Las secciones narrativas vacías se omiten; las listas nulas se normalizan a `[]`.
