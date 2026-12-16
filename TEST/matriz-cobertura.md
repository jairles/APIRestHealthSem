# Matriz de cobertura — aspecto evaluado × categoría

La matriz cruza los **5 aspectos evaluados** con las **4 categorías** del corpus (5 casos por
categoría, 20 casos principales). Cada celda indica el número de casos de la categoría que
ejercitan el aspecto y, entre paréntesis, los números de caso (el sufijo de `CP-…-NN`). Un caso
puede cubrir varios aspectos.

- **A. CP-COM:** datos completos.
- **B. CP-INC:** datos incompletos.
- **C. CP-HOS:** orígenes, idiomas y sistemas de codificación diferentes.
- **D. CP-AMB:** situaciones ambiguas, duplicadas o erróneas.

## 1. Matriz principal

| Aspecto evaluado | A. CP-COM | B. CP-INC | C. CP-HOS | D. CP-AMB | Total casos | Cobertura sobre 20 |
|---|---:|---:|---:|---:|---:|---:|
| **1. Transformación FHIR R5** | 5 (01–05) | 2 (02, 05) | 4 (01, 03, 04, 05) | 1 (05) | **12** | 60 % |
| **2. Conservación del significado clínico** | 5 (01–05) | 3 (02, 04, 05) | 4 (01, 03, 04, 05) | 4 (01, 02, 03, 05) | **16** | 80 % |
| **3. Validación estructural** | 5 (01–05) | 5 (01–05) | 4 (01, 02, 04, 05) | 4 (01, 03, 04, 05) | **18** | 90 % |
| **4. Identificación de errores** | 0 | 3 (01, 03, 04) | 4 (02, 03, 04, 05) | 5 (01–05) | **12** | 60 % |
| **5. Utilidad de la interfaz** | 2 (01, 05) | 3 (01, 02, 03) | 1 (02) | 2 (04, 05) | **8** | 40 % |
| **Total de marcas por categoría** | **17** | **16** | **17** | **16** | **66** | — |

> **Lectura:** todos los aspectos tienen cobertura en al menos 3 categorías y ningún aspecto queda
> sin casos. La validación estructural es el aspecto más cubierto (18/20) y la utilidad de la
> interfaz el menos cubierto (8/20), concentrado en los casos con rechazo, respuesta `201` mínima o
> brecha de presentación de errores. El detalle cualitativo de cada marca está en la ficha del caso
> y en la tabla resumen de [`resumen.md`](resumen.md).

## 2. Cobertura por categoría

| Categoría | Casos | Aspectos cubiertos por la categoría | Sin incidencia | Con brecha | Rechazados |
|---|---:|---|---:|---:|---:|
| A. CP-COM | 5 | 1, 2, 3, 5 | 5 | 0 | 0 |
| B. CP-INC | 5 | 1, 2, 3, 4, 5 | 1 | 2 | 2 |
| C. CP-HOS | 5 | 1, 2, 3, 4, 5 | 1 | 3 | 1 |
| D. CP-AMB | 5 | 1, 2, 3, 4, 5 | 0 | 4 | 1 |
| **Total** | **20** | **1–5** | **7** | **9** | **4** |

- Las categorías **B, C y D** cubren los cinco aspectos; **A** se centra en transformación,
  significado, validación y utilidad del `201` (no incluye rechazos ni errores, que se concentran
  en B, C y D).
- Los **4 rechazos principales** (`CP-INC-01`, `CP-INC-03`, `CP-HOS-02`, `CP-AMB-04`) se centran
  en validación estructural e identificación de errores; `CP-AMB-05` añade una variante rechazada
  de JSON mal formado a un caso principal aceptado.
- Los **9 casos aceptados con brecha** son `CP-INC-04`, `CP-INC-05`, `CP-HOS-03`, `CP-HOS-04`,
  `CP-HOS-05`, `CP-AMB-01`, `CP-AMB-02`, `CP-AMB-03` y `CP-AMB-05`.
- Los **3 casos de riesgo alto** (`CP-HOS-03`, `CP-AMB-02`, `CP-AMB-03`) cubren los aspectos 2
  (significado clínico) y 4 (identificación de errores); `CP-HOS-03` cubre además el aspecto 1
  (transformación FHIR R5).

## 3. Trazabilidad de aspectos por caso

| Caso | Aspectos | Resultado esperado (API actual) | Brecha / incidencia | Riesgo |
|---|---|---|---|---|
| CP-COM-01 | 1, 2, 3, 5 | `201`; 12 entradas | Observaciones solo narrativas | Medio |
| CP-COM-02 | 1, 2, 3 | `201`; 12 entradas | Observaciones solo narrativas | Medio |
| CP-COM-03 | 1, 2, 3 | `201`; 14 entradas | Sin `Observation`; sin diagnóstico secundario | Medio |
| CP-COM-04 | 1, 2, 3 | `201`; 13 entradas | Valores críticos no estructurados | Medio |
| CP-COM-05 | 1, 2, 3, 5 | `201`; 13 entradas | Fragilidad/constantes solo narrativas | Medio |
| CP-INC-01 | 3, 4, 5 | `400 problem+json` | Nombres de campo en inglés (mejora menor) | Bajo |
| CP-INC-02 | 1, 2, 3, 5 | `201`; 6 entradas; 3 secciones | Aviso por informe mínimo no implementado | Bajo |
| CP-INC-03 | 3, 4, 5 | `400` Spring (no `problem+json`) | Error de fecha sin `problem+json` ni campo | Bajo |
| CP-INC-04 | 2, 3, 4 | `201`; 7 entradas; 6 secciones | Aviso por falta de cifras/unidades/rangos no implementado | Medio |
| CP-INC-05 | 1, 2, 3 | `201`; 11 entradas; 7 secciones | Aviso por falta de códigos no implementado | Medio |
| CP-HOS-01 | 1, 2, 3 | `201`; 11 entradas | Observaciones solo narrativas | Bajo |
| CP-HOS-02 | 3, 4, 5 | `400` Spring (no `problem+json`) | Error de fecha no ISO sin `problem+json` | Bajo |
| CP-HOS-03 | 1, 2, 4 | `201` técnico; 11 entradas | **SNOMED CT etiquetado como CIE-10** | **Alto** |
| CP-HOS-04 | 1, 2, 3, 4 | `201`; 11 entradas | LOINC/valores/unidades solo narrativos | Medio |
| CP-HOS-05 | 1, 2, 3, 4 | `201`; 10 entradas | Códigos locales etiquetados como CIE-10/local | Medio |
| CP-AMB-01 | 2, 3, 4 | `201`; 13 entradas | Duplicados sin aviso ni deduplicación | Medio |
| CP-AMB-02 | 2, 4 | `201`; 9 entradas | Contradicciones internas sin detección | **Alto** |
| CP-AMB-03 | 2, 3, 4 | `201`; 9 entradas | Unidades/valores imposibles sin validación | **Alto** |
| CP-AMB-04 | 3, 4, 5 | `400 problem+json` (2 payloads); `400` Spring (1) | Fecha inexistente sin `problem+json` | Medio |
| CP-AMB-05 | 1, 2, 3, 4, 5 | `201` (válido); `400` Spring (malformado) | Códigos inválidos sin aviso; JSON mal formado sin `problem+json` | Medio |

## 4. Notas de interpretación

- **Aspecto 1** no se marca en casos cuyo interés es exclusivamente el rechazo o la validación sin
  llegar a generar Bundle (`CP-INC-01`, `CP-INC-03`, `CP-HOS-02`, `CP-AMB-04`); en `CP-AMB-05` sí
  se marca porque el payload válido llega a mapearse y el mal formado no.
- **Aspecto 2** se marca cuando el caso permite evaluar si el significado clínico se conserva o se
  corrompe, incluso si el resultado actual es una brecha (`CP-HOS-03`, `CP-AMB-02`,
  `CP-AMB-03`).
- **Aspecto 3** incluye validación de campos y formatos, reglas cruzadas de fechas, omisión de
  secciones vacías y normalización de listas, además de comprobar que un payload inválido no llega
  al mapper.
- **Aspecto 4** distingue el rechazo correcto con `problem+json` (`CP-INC-01`, `CP-AMB-04`) del
  rechazo con error opaco de Spring (`CP-INC-03`, `CP-HOS-02`, `CP-AMB-05` variante) y de la
  ausencia de detección en casos aceptados con brecha.
- **Aspecto 5** se centra en la respuesta al cliente: `201` con `Location` y cuerpo útil,
  `problem+json` con campo/mensaje, y la utilidad de los mensajes para corregir la petición.
- Las variantes de `CP-INC-03`, `CP-AMB-04` y `CP-AMB-05` no crean casos nuevos: refuerzan los
  aspectos 3, 4 y 5 del caso al que pertenecen.
