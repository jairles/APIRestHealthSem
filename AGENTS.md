# AGENTS.md

## Objetivo del proyecto

La API REST constituye la frontera de integración de la solución. Recibe el mensaje en JSON o XML, verifica que la estructura y los datos obligatorios sean válidos, aplica las reglas de normalización semántica y transforma la información de entrada en los recursos FHIR R5 definidos para el informe de alta. Después de completar estas comprobaciones, la API envía los recursos al servidor FHIR y devuelve al sistema origen una respuesta que informa del resultado de la operación, incluyendo los errores o advertencias que deban ser corregidos.

> Estado actual: la API solo acepta JSON. El mapeo a Bundle FHIR R5 y el envío al servidor FHIR están implementados en `discharge/fhir/` bajo el perfil `fhir`; `GET`/`PUT`/`DELETE` de ese repositorio siguen sin lógica. El perfil por defecto (en memoria) es el funcional. No añadas HL7 ni persistencia por iniciativa propia sin que la tarea lo pida.

## Resumen del proyecto

- API REST Spring Boot 4.1.3 para **informes de alta hospitalaria** (`DischargeReport`). Java 25, wrapper de Maven, almacenamiento en memoria por defecto, sin base de datos.
- Paquete base `com.health.healthsem`; groupId `com.health`; artefacto `healthsem-api`.
- Recurso: `/api/v1/discharge-reports`. El listado devuelve resúmenes; `GET /{id}` devuelve el informe completo anidado.
- Contrato: JSON anidado en `document`, `issuingInstitution`, `patient` y `careProcess`. `README.md` y `requests.http` son los ejemplos de referencia.
- Los identificadores de código y las claves JSON están en **inglés**; los comentarios, mensajes de validación y README están en **español**. Mantén esa separación.
- No reintroduzcas `com.example`, `Product` ni nomenclatura de productos/catálogo. El destino es FHIR R5: el mapeo y el envío al servidor FHIR ya existen bajo el perfil `fhir`.

## Comandos

- Verificación final: `.\mvnw.cmd -B -ntp clean verify` (Windows PowerShell). Linux/macOS/CI: `./mvnw -B -ntp verify`.
- Solo tests: `.\mvnw.cmd -B -ntp test`.
- Una clase de test: `.\mvnw.cmd -B -ntp -Dtest=DischargeReportApiIntegrationTest test`.
- Un método de test: `.\mvnw.cmd -B -ntp -Dtest=DischargeReportApiIntegrationTest#createsRetrievesUpdatesAndDeletesAReport test`.
- Si `verify` falla por Spotless, ejecuta `.\mvnw.cmd spotless:apply` y vuelve a ejecutarlo. Spotless solo elimina imports sin usar, recorta espacios y añade salto de línea final; no es un formateador completo.
- Maven Enforcer falla al inicio si no se usa JDK >= 25 y Maven >= 3.9.
- Ejecutar en local: `.\mvnw.cmd spring-boot:run`. OpenAPI: `/v3/api-docs`; Swagger UI: `/swagger-ui.html`.
- Perfil FHIR (`POST` construye y envía el Bundle; `GET`/`PUT`/`DELETE` no funcionan): `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=fhir"`.
- En PowerShell, las propiedades `-D` con puntos deben ir entre comillas; sin comillas, `-Dspring-boot.run.profiles=fhir` se parte y Maven falla con `Unknown lifecycle phase ".run.profiles=fhir"`.
- springdoc debe mantenerse en 3.x para Spring Boot 4; no lo bajes a 2.x.
- HAPI FHIR R5: versión fijada en la propiedad `hapi-fhir.version` (`ca.uhn.hapi.fhir:hapi-fhir-structures-r5`). No la cambies sin probar el mapeo y la serialización.
- Un `401` al consultar `maven.pkg.github.com/FHIR/fhir-test-cases` es un warning no bloqueante del build; no lo persigas.

## Arquitectura

- Paquete de funcionalidad `src/main/java/com/health/healthsem/discharge/`:
  - Records de dominio en la raíz del paquete; DTO de petición/respuesta en `discharge/dto`.
  - `DischargeReportMapper` es una utilidad estática sin estado; `DischargeReportService` contiene las reglas de negocio; el controlador solo gestiona HTTP.
  - `DischargeReportRepository` es una interfaz con dos implementaciones por perfil: `@Profile("fhir")` (`FhirDischargeReportRepository`) y `@Profile("!fhir")` (`InMemoryDischargeReportRepository`). Debe haber exactamente una activa; si no, el arranque falla por ambigüedad.
  - Bajo el perfil `fhir`, `findById`/`findAll`/`update` devuelven `null` y `deleteById` `false`: no los llames ni escribas tests que los usen.
- Código transversal: `common/` (`PageResponse`, tratamiento de errores RFC 9457) y `config/`.
- El alcance actual mantiene el repositorio en memoria y la paginación/errores existentes. No mezcles una refactorización de persistencia o del contrato de errores si no se pide.
- Si añades JPA, síguelo con perfiles: una implementación más con `@Profile` y sin solapar con `fhir` ni con la de memoria.

## FHIR R5

- `FhirBundleMapper` es una utilidad estática; `toBundle(report)` construye el `Bundle` de tipo `transaction`. La primera entrada es la `Composition`; después van Patient, Organization, Practitioner, Encounter, Condition, Procedure, AllergyIntolerance y MedicationStatement. Cada entrada lleva `request` (PUT condicional si hay identificador, POST si no).
- `FhirServerClient` (`@Profile("fhir")`) envía el Bundle a `app.fhir.server-url` (`http://localhost:8081/fhir` por defecto) con `RestClient`, registra la respuesta y lanza `FhirServerException` ante error. `FhirServerExceptionHandler` la traduce a `502`/`503` `problem+json`; un envío correcto mantiene el `201`.
- La configuración `app.fhir.server-url`, `connect-timeout` y `read-timeout` está en `application.yml` y se puede sobreescribir por entorno.
- `FhirReferences` genera `urn:uuid:` deterministas a partir del id del informe y del tipo de recurso; las referencias internas resuelven sin enviar antes los recursos.
- `FhirCodeSystems` usa URLs locales `https://healthsem.example/...` con `TODO` de catalogación oficial; no inventes sistemas canónicos.
- Quirks de R5 en HAPI: `Organization` usa `contact` (`ExtendedContactDetail`), no `telecom`/`address` propios; `Encounter` usa `class_` (lista, `addClass_`) y `actualPeriod`; el core R5 expone `MedicationStatement`, no `MedicationUsage`; `CompositionStatus` es `FINAL` (no `FINISHED`).
- Fechas FHIR: `birthDate` con `DateType` (precisión día) y `reportDateTime` convertido con `Date.from(...toInstant())`; no metas `LocalDate`/`Instant` directamente en el modelo R5.
- El mapeo de `admissionType` a la clase de encuentro es heurístico y está pendiente de confirmar con datos reales; no lo presentes como definitivo.
- Si un recurso no tiene datos, no se añade al Bundle o se omiten sus secciones; las secciones narrativas vacías se descartan.

## Logging

- Log4j2 vía `spring-boot-starter-log4j2`; `spring-boot-starter-logging` (Logback) está excluido. No lo reintroduzcas.
- Configuración en `src/main/resources/log4j2-spring.xml`; escribe en consola y en `logs/healthsem-api.log` (ignorado por git), con rotación a 10 MB.
- `com.health.healthsem.discharge.fhir` está en `DEBUG`: al guardar con perfil `fhir` se registra el Bundle completo en JSON con sangría.
- Los ficheros de `logs/` contienen datos clínicos sintéticos o reales según el entorno: no los versiones ni los compartas.

## Contrato y validación

- `reportDateTime` es `OffsetDateTime` en la entrada; `birthDate` es `LocalDate`. Jackson serializa las fechas de respuesta en UTC (`...Z`) y los tests lo esperan así.
- `sexCode` es el enum `M`, `F`, `O`, `U`.
- Los campos obligatorios usan Jakarta Validation. Las reglas cruzadas son métodos `@AssertTrue` en los records de petición; la fecha de nacimiento no puede ser posterior a la fecha del informe.
- `address` es opcional: si se envía, al menos un campo debe tener contenido. Cada elemento de `procedures[]`/`allergies[]` necesita `description` o `code`. Las listas nulas se convierten en `[]`.
- Los DTO de respuesta usan `@JsonInclude(NON_NULL)`; los campos opcionales no informados se omiten y las listas siguen serializándose como `[]`.
- Para validar elementos de listas usa `List<@Valid X>` en el argumento de tipo, no `@Valid` en el campo de la lista.
- `GlobalExceptionHandler` cubre validación y 404 como `application/problem+json`. El JSON mal formado, los enums desconocidos y los errores de conversión de tipos siguen usando el 400 por defecto de Spring; es una carencia conocida.
- La seguridad está abierta a propósito (`permitAll`); el endurecimiento de autenticación es una fase posterior. No lo mezcles con cambios no relacionados.

## Tests y datos

- `DischargeReportApiIntegrationTest` es una suite completa `@SpringBootTest` + `@AutoConfigureMockMvc`; no necesita servicios externos.
- Tests FHIR: `FhirBundleMapperTest` (mapeo y serialización R5), `FhirReferencesTest`, `FhirServerClientTest` (envío con `MockRestServiceServer`), `FhirServerApiIntegrationTest` (201/502/503 con `FhirServerClient` simulado) y `FhirProfileWiringTest` (`@ActiveProfiles("fhir")`). Ninguno necesita un servidor FHIR real.
- `serializesBundleAsJson` usa `FhirContext.forR5().newJsonParser()`; mantén ese patrón para comprobar el Bundle.
- Las fixtures JSON están en `src/test/resources/fixtures/`. Usa solo datos sintéticos.
- El repositorio en memoria se comparte entre métodos de test; usa `greaterThanOrEqualTo` para los totales en lugar de recuentos exactos.
- Nunca añadas datos reales de pacientes a tests, fixtures, `requests.http`, logs ni ejemplos. Los datos de salud son sensibles.

## Higiene del repositorio

- `.gitattributes` fuerza LF en Java/XML/YAML/MD; `.editorconfig` usa 4 espacios en Java, 2 en YAML y tabulaciones en XML. Evita reformateos masivos.
- `doc/` y `nosube/` son material de trabajo local ignorado; nunca los añadas al repositorio.
- `mvnw` debe seguir siendo ejecutable; CI y Docker ejecutan `chmod +x mvnw`.
- Docker: build multi-etapa con JDK 25, runtime JRE 25 y usuario sin privilegios.
