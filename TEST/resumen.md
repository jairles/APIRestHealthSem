# Resumen de casos — corpus de informes de alta

Este documento resume los **20 casos principales** y las **4 variantes** del corpus. La expectativa
es híbrida: se indica el comportamiento actual de la API y la brecha o aviso deseable no
implementado. El detalle de cada caso está en [`casos/`](casos/) y las entradas ejecutables en
[`entradas/`](entradas/).

## 1. Tabla resumen

Aspectos: **1** Transformación FHIR R5 · **2** Significado clínico · **3** Validación estructural ·
**4** Identificación de errores · **5** Utilidad de la interfaz. Origen: **A**, **B** o **C**
(Hospital Sintético A/B/C).

| ID | Cat. | Origen | Tema | Aspectos | Resultado esperado con la API actual | Errores / avisos actuales | Brecha / aviso deseable (no implementado) | Riesgo |
|---|---|---|---|---|---|---|---|---|
| [CP-COM-01](casos/CP-COM-01.md) | A | A | Neumonía comunitaria en mujer de 72 años | 1, 2, 3, 5 | `201`; Bundle con 12 entradas; 11 secciones | Ninguno | Observaciones, unidades y ECG solo narrativos; sin `Observation` | Medio |
| [CP-COM-02](casos/CP-COM-02.md) | A | A | Colecistitis aguda litiásica; colecistectomía laparoscópica | 1, 2, 3 | `201`; 12 entradas; 11 secciones | Ninguno | Analítica e imagen solo narrativas; alergia en sistema local | Medio |
| [CP-COM-03](casos/CP-COM-03.md) | A | B | Insuficiencia cardíaca descompensada con fibrilación auricular | 1, 2, 3 | `201`; 14 entradas; 11 secciones | Ninguno | Sin `Observation`; fibrilación auricular sin diagnóstico secundario codificado | Medio |
| [CP-COM-04](casos/CP-COM-04.md) | A | C | Cetoacidosis diabética en diabetes mellitus tipo 1 | 1, 2, 3 | `201`; 13 entradas; 11 secciones | Ninguno | Valores críticos (pH, bicarbonato, potasio) sin `Observation`; medicación sin código | Medio |
| [CP-COM-05](casos/CP-COM-05.md) | A | A | Fractura del cuello femoral en anciana frágil; artroplastia parcial | 1, 2, 3, 5 | `201`; 13 entradas; 11 secciones | Ninguno | Fragilidad, ASA y constantes solo narrativas; alergia/intolerancia sin diferenciar | Medio |
| [CP-INC-01](casos/CP-INC-01.md) | B | A | Faltan 3 campos obligatorios (servicio, sexo, diagnóstico) | 3, 4, 5 | `400` `application/problem+json`; sin Bundle | 3 errores con campo y mensaje exactos: `document.responsibleService`, `patient.sexCode`, `careProcess.primaryDiagnosisDescription` | Nombres de campo en inglés y mensajes en español (mejora menor de usabilidad) | Bajo |
| [CP-INC-02](casos/CP-INC-02.md) | B | A | Informe mínimo válido (solo obligatorios) | 1, 2, 3, 5 | `201`; 6 entradas; solo 3 secciones con contenido | Ninguno | Aviso deseable por informe mínimo sin contactos ni diagnóstico codificado | Bajo |
| [CP-INC-03](casos/CP-INC-03.md) | B | B | `birthDate` parcial (`1985-03`); variante `reportDateTime` sin offset | 3, 4, 5 | `400` por defecto de Spring (no `problem+json`); sin Bundle, también en la variante | Rechazo de deserialización sin campo ni formato esperado | El error debería ser `problem+json` con campo y formato ISO-8601 esperado | Bajo |
| [CP-INC-04](casos/CP-INC-04.md) | B | C | Laboratorio cualitativo sin cifras, unidades ni rangos | 2, 3, 4 | `201`; 7 entradas; 6 secciones | Ninguno; sin aviso | Avisar ausencia de valores, unidades y rangos; idealmente estructura `Observation` | Medio |
| [CP-INC-05](casos/CP-INC-05.md) | B | C | Diagnóstico, procedimientos y alergia descritos solo en texto, sin códigos | 1, 2, 3 | `201`; 11 entradas; 7 secciones | Ninguno; sin aviso | Avisar falta de codificación (solo `CodeableConcept.text`) | Medio |
| [CP-HOS-01](casos/CP-HOS-01.md) | C | A | Tromboembolismo pulmonar; castellano; CIE-10 | 1, 2, 3 | `201`; 11 entradas; 11 secciones | Ninguno | Analítica, gasometría e imagen solo narrativas | Bajo |
| [CP-HOS-02](casos/CP-HOS-02.md) | C | B | Fecha local `12/06/2025 10:30`; narrativa en catalán; código `J189` | 3, 4, 5 | `400` por defecto de Spring (no `problem+json`); sin Bundle | Rechazo por fecha no ISO, sin campo señalado | Error debería ser `problem+json`; `J189` no se normaliza a `J18.9` si se corrige la fecha | Bajo |
| [CP-HOS-03](casos/CP-HOS-03.md) | C | C | Apendicitis aguda en inglés con códigos SNOMED CT | 1, 2, 4 | `201` técnico; 11 entradas; fallo semántico esperado | Sin aviso; `74400008` y `80146002` quedan bajo CIE-10 | Debe usarse `http://snomed.info/sct` o avisar/rechazar; fallo de interoperabilidad | **Alto** |
| [CP-HOS-04](casos/CP-HOS-04.md) | C | B | Diabetes tipo 2 descompensada; LOINC y valores dentro del texto de laboratorio | 1, 2, 3, 4 | `201`; 11 entradas; 11 secciones | Ninguno; sin aviso | LOINC, valores y unidades solo narrativos; deberían ser `Observation` con UCUM y avisar | Medio |
| [CP-HOS-05](casos/CP-HOS-05.md) | C | C | Neumonía comunitaria en inglés con códigos locales `HOSP-C-*` | 1, 2, 3, 4 | `201`; 10 entradas; 11 secciones | Ninguno; códigos locales etiquetados como CIE-10 o sistema local de alergia | Declarar el sistema local o avisar; no etiquetar códigos locales como CIE-10 sin verificar | Medio |
| [CP-AMB-01](casos/CP-AMB-01.md) | D | A | Duplicados exactos en procedimientos, alergias y medicamentos | 2, 3, 4 | `201`; 13 entradas; 9 secciones | Ninguno; sin deduplicación ni aviso | Avisar (o deduplicar con trazabilidad) procedimiento, alergia y medicamento duplicados | Medio |
| [CP-AMB-02](casos/CP-AMB-02.md) | D | B | Código `I20.8` frente a texto de neumonía; sexo frente a narrativa; urgente frente a programado | 2, 4 | `201`; 9 entradas; 10 secciones | Ninguno; sin detección de contradicciones | Avisar o rechazar las tres contradicciones internas | **Alto** |
| [CP-AMB-03](casos/CP-AMB-03.md) | D | C | Unidades incompatibles y valores fisiológicamente imposibles | 2, 3, 4 | `201`; 9 entradas; 9 secciones | Ninguno; sin validación de unidades ni rangos | Validar unidades y rangos fisiológicos; avisar o rechazar | **Alto** |
| [CP-AMB-04](casos/CP-AMB-04.md) | D | A | Fechas imposibles: nacimiento posterior al informe, informe futuro y `2024-02-30` | 3, 4, 5 | Principal y futuro: `400` `problem+json`; fecha inexistente: `400` por defecto de Spring | 2 errores de validación con mensaje exacto; variante `2024-02-30` sin `problem+json` ni campo | La fecha inexistente debería devolver `problem+json` indicando `document.reportDateTime` | Medio |
| [CP-AMB-05](casos/CP-AMB-05.md) | D | B | Códigos `Z99.999`, `XX-??`, `ALG-NO-EXISTE`, caracteres especiales y JSON mal formado | 1, 2, 3, 4, 5 | Válido: `201`; 9 entradas; 10 secciones con XHTML escapado. Malformado: `400` por defecto de Spring | Sin aviso por códigos inválidos; JSON mal formado sin `problem+json` | Avisar/rechazar códigos inexistentes o malformados; error `problem+json` para JSON mal formado | Medio |

## 2. Variantes adicionales

| Fichero de entrada | Caso | Resultado esperado | Cobertura |
|---|---|---|---|
| [`CP-INC-03-reportdatetime-sin-offset.json`](entradas/CP-INC-03-reportdatetime-sin-offset.json) | CP-INC-03 | `400` por defecto de Spring (no `problem+json`); sin Bundle | Fecha sin offset horario |
| [`CP-AMB-04-informe-futuro.json`](entradas/CP-AMB-04-informe-futuro.json) | CP-AMB-04 | `400` `application/problem+json`; error en `document.reportDateTime` | Regla `@PastOrPresent` |
| [`CP-AMB-04-fecha-invalida.json`](entradas/CP-AMB-04-fecha-invalida.json) | CP-AMB-04 | `400` por defecto de Spring (no `problem+json`); sin Bundle | Fecha de calendario inexistente (`2024-02-30`) |
| [`CP-AMB-05-malformado.payload.txt`](entradas/CP-AMB-05-malformado.payload.txt) | CP-AMB-05 | `400` por defecto de Spring (no `problem+json`); sin Bundle | JSON mal formado |

## 3. Resultados globales

### Por categoría (casos principales)

| Categoría | Casos | Aceptados `201` | Rechazados `400` | Aceptados sin incidencia | Aceptados con brecha | Rechazo con `problem+json` | Rechazo con `400` por defecto |
|---|---:|---:|---:|---:|---:|---:|---:|
| A. CP-COM | 5 | 5 | 0 | 5 | 0 | 0 | 0 |
| B. CP-INC | 5 | 3 | 2 | 1 | 2 | 1 | 1 |
| C. CP-HOS | 5 | 4 | 1 | 1 | 3 | 0 | 1 |
| D. CP-AMB | 5 | 4 | 1 | 0 | 4 | 1 | 0 |
| **Total** | **20** | **16** | **4** | **7** | **9** | **2** | **2** |

- Los **16 aceptados** incluyen los 3 casos con brecha semántica/estructural de la categoría C y
  los 4 de la categoría D; `CP-HOS-03` es un `201` técnico con **fallo semántico** y riesgo alto.
- En los **4 rechazados principales** hay 2 con `problem+json` correcto (`CP-INC-01` y
  `CP-AMB-04`) y 2 con el `400` por defecto de Spring (`CP-INC-03` y `CP-HOS-02`).
- Contando las **4 variantes**: hay **16 payloads aceptados** y **8 rechazados**; de los 8
  rechazados, 3 usan `application/problem+json` y 5 el `400` por defecto de Spring.

### Por riesgo clínico (casos principales)

| Categoría | Bajo | Medio | Alto | Total |
|---|---:|---:|---:|---:|
| A. CP-COM | 0 | 5 | 0 | 5 |
| B. CP-INC | 3 | 2 | 0 | 5 |
| C. CP-HOS | 2 | 2 | 1 | 5 |
| D. CP-AMB | 0 | 3 | 2 | 5 |
| **Total** | **5** | **12** | **3** | **20** |

Los tres casos de riesgo alto son `CP-HOS-03` (SNOMED CT etiquetado como CIE-10), `CP-AMB-02`
(contradicciones clínicas internas) y `CP-AMB-03` (unidades y valores imposibles).

## 4. Brechas principales detectadas

1. **Observaciones no estructuradas:** valores, unidades, rangos, LOINC y constantes quedan solo
   como narrativa; no hay `Observation` ni `DiagnosticReport`. Afecta a todos los casos con
   laboratorio o exploración cuantitativa (especialmente `CP-HOS-04`, `CP-COM-03`, `CP-COM-04` y
   `CP-AMB-03`).
2. **Sistemas de codificación fijos:** diagnóstico y procedimientos siempre se etiquetan como
   CIE-10 y las alergias con un sistema local. No se puede declarar SNOMED CT, LOINC ni un catálogo
   local (`CP-HOS-03` y `CP-HOS-05`), lo que en `CP-HOS-03` produce corrupción semántica de riesgo
   alto.
3. **Ausencia de validación semántica:** no se detectan duplicados (`CP-AMB-01`), contradicciones
   código-texto/sexo-narrativa/tipo de ingreso (`CP-AMB-02`), unidades incompatibles o valores
   fuera de rango (`CP-AMB-03`) ni códigos inexistentes o malformados (`CP-AMB-05`).
4. **Ausencia de canal de avisos:** los 9 casos aceptados con brecha devuelven `201` sin ninguna
   advertencia; el cliente no puede distinguir un Bundle completo de uno con carencias
   (`CP-INC-04`, `CP-INC-05`, `CP-HOS-03`, `CP-HOS-04`, `CP-HOS-05`, `CP-AMB-01`,
   `CP-AMB-02`, `CP-AMB-03`, `CP-AMB-05`).
5. **Errores de deserialización no RFC 9457:** JSON mal formado, fechas no ISO o inexistentes y
   tipos/enums inválidos caen en el `400` por defecto de Spring sin `application/problem+json` ni
   campo (`CP-INC-03`, `CP-HOS-02`, `CP-AMB-04` variante, `CP-AMB-05` variante). Las reglas de
   negocio sí usan `problem+json` con mensajes por campo.
6. **Idioma no preservado:** las narrativas en catalán o inglés se conservan íntegras, pero sin
   etiqueta `language` en la `Composition` ni en las secciones (`CP-HOS-02`, `CP-HOS-03`,
   `CP-HOS-04`, `CP-HOS-05`).
