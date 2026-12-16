# HealthSem API

API REST para el intercambio de **informes de alta hospitalaria** entre centros
sanitarios, base del TFG **HealthSem**.

El recurso principal es `DischargeReport`. El contrato usa clases y claves JSON
en inglés, con la información anidada en cuatro secciones: `document`,
`issuingInstitution`, `patient` y `careProcess`. El proyecto incluye contrato
OpenAPI, errores en formato estándar (RFC 9457), validación declarativa,
pruebas de integración de extremo a extremo y comprobaciones automáticas de
entorno y formato.

> **Datos de salud.** Este API maneja información clínica y datos
> identificativos de pacientes. Usa únicamente datos sintéticos mientras la
> autenticación y el resto de medidas de seguridad sigan pendientes. Lee la
> sección [Seguridad](#seguridad) antes de desplegarlo.

## Stack

| Pieza | Versión | Nota |
|---|---|---|
| Java | 25 (LTS) | Soporte hasta 2030 |
| Spring Boot | 4.1.3 | Línea 4.0 pierde soporte open source el 31/12/2026 |
| Maven | wrapper incluido | No hace falta instalar Maven |
| springdoc-openapi | 3.2.0 | Línea 3.x, la compatible con Spring Boot 4 |
| HAPI FHIR (R5) | 9.0.1 | Modelo y parser para el Bundle del informe |

## Arrancar

```bash
./mvnw spring-boot:run
```

La aplicación escucha en `http://localhost:8082`.

```bash
./mvnw test          # pruebas de integración
./mvnw verify        # tests + enforcer + comprobación de formato
./mvnw package       # genera target/healthsem-api-0.0.1-SNAPSHOT.jar
```

Solo necesitas un JDK 25 en el `PATH`; Maven lo descarga el wrapper. El build
falla si no se usa JDK 25+ o Maven 3.9+ (Maven Enforcer).

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/v1/discharge-reports?page=0&size=20` | Listado paginado de **resúmenes** (`size` máximo 100) |
| GET | `/api/v1/discharge-reports/{id}` | Detalle completo del informe por UUID |
| POST | `/api/v1/discharge-reports` | Registra un informe (devuelve `201` y cabecera `Location`) |
| PUT | `/api/v1/discharge-reports/{id}` | Reemplaza un informe existente |
| DELETE | `/api/v1/discharge-reports/{id}` | Elimina un informe (`204`) |
| GET | `/actuator/health` | Health check con sondas liveness/readiness |

El listado devuelve un resumen con `id`, `reportType`, `reportDateTime`,
`patientFullName`, `responsibleService`, `createdAt` y `updatedAt`. El detalle
completo solo se obtiene en `GET /api/v1/discharge-reports/{id}` para no
exponer datos clínicos al navegar por el listado.

## Modelo del contrato

El cuerpo de entrada y de salida tiene esta forma:

```json
{
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2024-06-12T10:30:00+02:00",
    "responsibleProfessionalId": "PROF-001",
    "responsibleProfessionalName": "Dra. Elena Martin Ruiz",
    "responsibleService": "Cardiologia"
  },
  "issuingInstitution": {
    "ciasCode": "CIAS-28001",
    "centerName": "Hospital Universitario de Ejemplo",
    "address": {
      "roadType": "Calle",
      "roadName": "Mayor",
      "buildingNumber": "10",
      "postalCode": "28001",
      "municipality": "Madrid",
      "province": "Madrid",
      "country": "ES"
    },
    "phone": "+34910000000",
    "email": "informes@hospital-ejemplo.test"
  },
  "patient": {
    "firstName": "Ana",
    "firstSurname": "Garcia",
    "secondSurname": "Lopez",
    "birthDate": "1985-03-15",
    "sexCode": "F",
    "documentType": "DNI",
    "documentNumber": "00000000T",
    "autonomicId": "AUT-123456",
    "address": {
      "roadType": "Avenida",
      "roadName": "de la Salud",
      "buildingNumber": "25",
      "postalCode": "28002",
      "municipality": "Madrid",
      "province": "Madrid",
      "country": "ES"
    },
    "phone": "+34600000000",
    "email": "ana.garcia@example.test"
  },
  "careProcess": {
    "dischargeReason": "Mejoria clinica y estabilidad hemodinamica",
    "admissionReason": "Dolor toracico de esfuerzo",
    "admissionType": "URGENTE",
    "physicalExaminationSummary": "Auscultacion cardiaca ritmica, sin soplos.",
    "laboratoryResultsSummary": "Troponinas dentro de rango.",
    "imagingResultsSummary": "Radiografia de torax sin hallazgos.",
    "otherTestsSummary": "ECG sin alteraciones agudas.",
    "clinicalEvolution": "Evolucion favorable durante el ingreso.",
    "primaryDiagnosisDescription": "Angina estable",
    "primaryDiagnosisCode": "I20.8",
    "procedures": [
      { "description": "Cateterismo cardiaco", "code": "PROC-001" },
      { "description": "Control de constantes vitales" }
    ],
    "dischargeTreatment": "Tratamiento antiagregante y control por su medico.",
    "generalRecommendations": "Dieta cardiosaludable y ejercicio moderado.",
    "dischargeMedications": [
      "Acido acetilsalicilico 100 mg",
      "Atorvastatina 20 mg"
    ],
    "allergies": [
      { "description": "Penicilina" },
      { "code": "ALL-002" }
    ],
    "followUpRecommendations": "Revision en consulta de cardiologia en 4 semanas."
  }
}
```

La respuesta de detalle añade `id`, `createdAt` y `updatedAt` en el nivel raíz.
Los `OffsetDateTime` de salida se normalizan a UTC (por ejemplo,
`2024-06-12T08:30:00Z`), que representa el mismo instante que la entrada con
offset `+02:00`.

### Datos del documento (`document`)

| Clave JSON | Descripción | Tipo | Obligatorio |
|---|---|---|---|
| `reportType` | Tipo normalizado de informe | texto | Sí (1..1) |
| `reportDateTime` | Fecha y hora en ISO 8601 | `OffsetDateTime` | Sí (1..1) |
| `responsibleProfessionalId` | Identificador del profesional responsable | texto | Sí (1..1) |
| `responsibleProfessionalName` | Nombre y apellidos del responsable | texto | Sí (1..1) |
| `responsibleService` | Servicio o unidad responsable | texto | Sí (1..1) |

### Institución emisora (`issuingInstitution`)

| Clave JSON | Descripción | Tipo | Obligatorio |
|---|---|---|---|
| `ciasCode` | Identificador CIAS del centro de origen | texto | Sí (1..1) |
| `centerName` | Denominación del centro sanitario | texto | Sí (1..1) |
| `address` | Dirección del centro | objeto | No (0..1) |
| `address.roadType` | Tipo de vía | texto / código | Condicional |
| `address.roadName` | Nombre de la vía | texto | Condicional |
| `address.buildingNumber` | Número o identificador del inmueble | texto | Condicional |
| `address.postalCode` | Código postal | texto | Condicional |
| `address.municipality` | Municipio | texto | Condicional |
| `address.province` | Provincia | texto | Condicional |
| `address.country` | País, preferentemente codificado | texto / código | Condicional |
| `phone` | Número de teléfono | texto | No (0..1) |
| `email` | Dirección de correo electrónico | texto | No (0..1) |

### Datos del paciente (`patient`)

| Clave JSON | Descripción | Tipo | Obligatorio |
|---|---|---|---|
| `firstName` | Nombre del paciente | texto | Sí (1..1) |
| `firstSurname` | Primer apellido | texto | Sí (1..1) |
| `secondSurname` | Segundo apellido, cuando proceda | texto | No (0..1) |
| `birthDate` | Fecha de nacimiento | `LocalDate` | Sí (1..1) |
| `sexCode` | Sexo/género (`M`, `F`, `O`, `U`) | código | Sí (1..1) |
| `documentType` | Tipo de documento identificativo | código | Sí (1..1) |
| `documentNumber` | DNI, tarjeta de residencia o pasaporte | texto | Sí (1..1) |
| `autonomicId` | Código de identificación personal autonómico | texto | Condicional (0..1) |
| `address` | Domicilio del paciente | objeto | No (0..1) |
| `phone` | Número de teléfono | texto | No (0..1) |
| `email` | Dirección de correo electrónico | texto | No (0..1) |

Códigos de `sexCode`:

| Código | Significado |
|---|---|
| `M` | male (hombre) |
| `F` | female (mujer) |
| `O` | other (otro) |
| `U` | unknown (desconocido) |

### Proceso asistencial (`careProcess`)

| Clave JSON | Descripción | Tipo | Obligatorio |
|---|---|---|---|
| `dischargeReason` | Motivo del alta | texto | Sí (1..1) |
| `admissionReason` | Motivo del ingreso | texto | Sí (1..1) |
| `admissionType` | Ingreso urgente o programado | código | Sí (1..1) |
| `physicalExaminationSummary` | Resumen de la exploración física | texto | No (0..1) |
| `laboratoryResultsSummary` | Resumen de resultados de laboratorio | texto | No (0..1) |
| `imagingResultsSummary` | Resumen de pruebas de imagen | texto | No (0..1) |
| `otherTestsSummary` | Resumen de otras pruebas complementarias | texto | No (0..1) |
| `clinicalEvolution` | Evolución y comentarios clínicos | texto | No (0..1) |
| `primaryDiagnosisDescription` | Descripción del diagnóstico principal | texto | Sí (1..1) |
| `primaryDiagnosisCode` | Código del diagnóstico | código | Condicional (0..1) |
| `procedures` | Procedimientos realizados | lista de objetos | No (0..*) |
| `procedures[].description` | Descripción de cada procedimiento | texto | Condicional |
| `procedures[].code` | Código de cada procedimiento | código | Condicional |
| `dischargeTreatment` | Tratamiento indicado al alta | texto | No (0..1) |
| `generalRecommendations` | Recomendaciones generales | texto | No (0..1) |
| `dischargeMedications` | Medicamentos prescritos al alta | lista de textos | No (0..*) |
| `allergies` | Alergias conocidas | lista de objetos | No (0..*) |
| `allergies[].description` | Descripción de la alergia | texto | Condicional |
| `allergies[].code` | Código de la alergia | código | Condicional |
| `followUpRecommendations` | Otras recomendaciones o indicaciones de seguimiento | texto | No (0..1) |

## Integración FHIR R5

La API mapea el informe a un Bundle FHIR R5 y lo envía al servidor FHIR cuando
se usa el perfil `fhir`. La dependencia es
`ca.uhn.hapi.fhir:hapi-fhir-structures-r5:9.0.1`, que aporta el modelo R5 y las
utilidades de HAPI.

El Bundle generado es de tipo `transaction` y contiene:

| Entradas | Recurso | Origen |
|---|---|---|
| 1 | `Composition` | Cabecera del documento y secciones narrativas |
| 1 | `Patient` | `patient` |
| 1 | `Organization` | `issuingInstitution` |
| 1 | `Practitioner` | `document.responsibleProfessional*` |
| 1 | `Encounter` | `careProcess` |
| 0..1 | `Condition` | Diagnóstico principal (`primaryDiagnosis*`) |
| 0..* | `Procedure` | `careProcess.procedures[]` |
| 0..* | `AllergyIntolerance` | `careProcess.allergies[]` |
| 0..* | `MedicationStatement` | `careProcess.dischargeMedications[]` |

Detalles del mapeo:

- Las referencias entre recursos usan `urn:uuid:` deterministas derivados del
  `id` del informe y del tipo de recurso, de modo que el Bundle es
  autoconsistente sin haber enviado antes cada recurso.
- Cada entrada lleva su `request`: las que tienen identificador (Patient,
  Organization, Practitioner) usan `PUT` condicional
  (`Resource?identifier=system|value`) y el resto usa `POST` con el tipo de
  recurso como URL.
- La `Composition` es siempre la primera entrada: tipo LOINC `18842-5`
  (`Discharge summary`), estado `final` y secciones narrativas para motivo de
  ingreso/alta, diagnóstico, exploración, pruebas, evolución, tratamiento,
  recomendaciones y seguimiento.
- R5 cambia algunos campos respecto a R4: `Organization` usa `contact`
  (`ExtendedContactDetail`) en lugar de `address`/`telecom` propios, y
  `Encounter` usa `class_` (0..*) y `actualPeriod`.
- El núcleo R5 de HAPI todavía expone `MedicationStatement` (no
  `MedicationUsage`), que es el recurso usado para la medicación al alta.
- Los sistemas de codificación locales (`https://healthsem.example/...`) y el
  uso de CIE-10 están marcados con `TODO` en `FhirCodeSystems`; deben
  confirmarse con el alcance definitivo del TFG.

### Perfil `fhir`

Por defecto la aplicación usa el repositorio en memoria. La implementación FHIR
se activa con el perfil `fhir`:

```bash
./mvnw spring-boot:run "-Dspring-boot.run.profiles=fhir"
```

En Windows:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=fhir"
```

> En PowerShell, las propiedades `-D` con puntos deben ir entre comillas; si no,
> Maven falla con `Unknown lifecycle phase ".run.profiles=fhir"`. También puedes
> usar `$env:SPRING_PROFILES_ACTIVE = "fhir"` antes del comando.

> **En construcción.** En este perfil `POST` construye el Bundle y lo envía al
> servidor FHIR; `GET`, `PUT` y `DELETE` todavía no tienen lógica. El perfil por
> defecto (sin perfil) mantiene el repositorio en memoria y sigue siendo el
> funcional.

### Conexión con el servidor FHIR

La URL y los timeouts se configuran en `application.yml`:

```yaml
app:
  fhir:
    server-url: http://localhost:8081/fhir
    connect-timeout: 5s
    read-timeout: 30s
```

Se puede sobreescribir por entorno, por ejemplo con
`APP_FHIR_SERVER_URL=http://fhir:8081/fhir`.

Al guardar un informe (`POST /api/v1/discharge-reports`) con el perfil `fhir`:

1. Se construye el Bundle `transaction` y se registra en `DEBUG`.
2. Se envía con `POST` a `server-url` (`Content-Type` y `Accept:
   application/fhir+json`).
3. La respuesta del servidor (código HTTP y cuerpo) se registra en `INFO`; si
   falla, en `ERROR`.
4. El API responde:
   - `201 Created` con `Location` si el servidor FHIR acepta el Bundle.
   - `502 Bad Gateway` (`application/problem+json`) si el servidor responde
     error; incluye `fhirStatus` y los diagnósticos del `OperationOutcome` en
     `errors`.
   - `503 Service Unavailable` si no se puede conectar o hay timeout.

Los tests del mapeo están en `FhirBundleMapperTest` y los del envío en
`FhirServerClientTest` y `FhirServerApiIntegrationTest`; ninguno necesita un
servidor FHIR real. `serializesBundleAsJson` comprueba que el Bundle se
serializa y se vuelve a leer con el parser R5 de HAPI.

## Logging

La aplicación usa **Log4j2** (`spring-boot-starter-log4j2`) en lugar de Logback.
`spring-boot-starter-logging` está excluido para evitar dos bindings de SLF4J.
La configuración está en `src/main/resources/log4j2-spring.xml`.

- Salida por consola y en `logs/healthsem-api.log`, relativo al directorio desde
  el que se ejecuta la aplicación (la raíz del proyecto en desarrollo).
- Rotación por tamaño (10 MB) con un máximo de 10 ficheros históricos
  comprimidos.
- El paquete `com.health.healthsem.discharge.fhir` está en `DEBUG`
  (`application.yml`): al guardar un informe con el perfil `fhir` se registra el
  Bundle completo en JSON con sangría.
- Con nivel `INFO` el Bundle no se serializa ni se escribe.
- `logs/` está en `.gitignore`; no versiones los ficheros generados.

> **Datos sensibles.** El Bundle registrado contiene información clínica e
> identificativa. Trata `logs/` como material sensible: no lo compartas ni lo
> subas al repositorio.

## Validación

- Los campos marcados como obligatorios usan `@NotBlank` o `@NotNull` y se
  validan antes de entrar al servicio.
- `reportDateTime` y `birthDate` deben ser pasados o presentes
  (`@PastOrPresent`).
- La fecha de nacimiento no puede ser posterior a la fecha del informe.
- `email` se valida con `@Email`; el resto de textos tienen límites de longitud.
- `address` es opcional, pero si se envía debe tener al menos un campo
  informado; un objeto `{}` se rechaza.
- Cada elemento de `procedures` y `allergies` debe informar `description` o
  `code`; un objeto `{}` se rechaza.
- `dischargeMedications` es una lista de textos no vacíos.
- Las listas ausentes se normalizan a `[]` en la respuesta para que el contrato
  sea consistente; los campos opcionales no informados se omiten
  (`@JsonInclude(NON_NULL)`).
- `sexCode` solo admite `M`, `F`, `O` o `U`; cualquier otro valor se rechaza al
  deserializar.

Todos los errores de validación se devuelven como `application/problem+json`
(RFC 9457) con un array `errors` que indica el campo y el mensaje.

## Ejemplo de uso

```bash
curl -X POST http://localhost:8080/api/v1/discharge-reports \
  -H "Content-Type: application/json" \
  -d @informe.json
```

La respuesta `201` incluye la cabecera `Location` apuntando al recurso creado.
Los campos opcionales no informados se omiten de la respuesta:

```json
{
  "id": "414625c5-7c84-4a60-b643-7a900280b41e",
  "document": {
    "reportType": "INFORME_ALTA",
    "reportDateTime": "2024-06-12T08:30:00Z",
    "responsibleProfessionalId": "PROF-001",
    "responsibleProfessionalName": "Dra. Elena Martin Ruiz",
    "responsibleService": "Cardiologia"
  },
  "issuingInstitution": {
    "ciasCode": "CIAS-28001",
    "centerName": "Hospital Universitario de Ejemplo"
  },
  "patient": {
    "firstName": "Ana",
    "firstSurname": "Garcia",
    "birthDate": "1985-03-15",
    "sexCode": "F",
    "documentType": "DNI",
    "documentNumber": "00000000T"
  },
  "careProcess": {
    "dischargeReason": "Mejoria clinica y estabilidad hemodinamica",
    "admissionReason": "Dolor toracico de esfuerzo",
    "admissionType": "URGENTE",
    "primaryDiagnosisDescription": "Angina estable",
    "procedures": [],
    "dischargeMedications": [],
    "allergies": []
  },
  "createdAt": "2026-12-12T14:03:45.956637Z",
  "updatedAt": "2026-12-12T14:03:45.956637Z"
}
```

El listado devuelve solo el resumen:

```json
{
  "content": [
    {
      "id": "414625c5-7c84-4a60-b643-7a900280b41e",
      "reportType": "INFORME_ALTA",
      "reportDateTime": "2024-06-12T08:30:00Z",
      "patientFullName": "Ana Garcia Lopez",
      "responsibleService": "Cardiologia",
      "createdAt": "2026-12-12T14:03:45.956637Z",
      "updatedAt": "2026-12-12T14:03:45.956637Z"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

Tienes peticiones completas listas para ejecutar en `requests.http`.

## Contrato OpenAPI

- Swagger UI: `http://localhost:8082/swagger-ui.html`
- JSON OpenAPI 3.1: `http://localhost:8082/v3/api-docs`

Para que otros equipos generen su cliente, exporta el contrato y repártelo:

```bash
curl -s http://localhost:8082/v3/api-docs -o openapi.json
```

Con ese fichero pueden generar un SDK con
`openapi-generator-cli generate -i openapi.json -g java -o cliente`.
Regenerar el contrato en cada release y versionarlo evita que cada consumidor
interprete el API a su manera. La exportación automática del contrato queda
pendiente para una fase posterior.

## Calidad y CI

- **Maven Enforcer** comprueba JDK 25+ y Maven 3.9+.
- **Spotless** elimina imports sin usar y espacios sobrantes. Se ejecuta con
  `./mvnw spotless:apply` para corregir y con `./mvnw verify` para validar.
- **GitHub Actions** ejecuta `./mvnw -B -ntp verify` en cada push y pull request
  (`.github/workflows/ci.yml`).
- El wrapper de Maven incluye la suma SHA-256 de la distribución descargada.

## Estructura

```
src/main/java/com/health/healthsem/
├── HealthSemApplication.java
├── config/
│   ├── OpenApiConfig.java      Metadatos del contrato
│   ├── SecurityConfig.java     Cadena de filtros, hoy con API abierto
│   └── CorsConfig.java         Orígenes permitidos por propiedad
├── common/
│   ├── PageResponse.java       Paginación genérica
│   └── error/
│       ├── GlobalExceptionHandler.java   Excepciones → ProblemDetail
│       └── ResourceNotFoundException.java
└── discharge/
    ├── DischargeReport.java              Modelo de dominio (record inmutable)
    ├── DocumentData.java                 Sección document
    ├── IssuingInstitution.java           Sección issuingInstitution
    ├── PatientData.java                  Sección patient
    ├── CareProcess.java                  Sección careProcess
    ├── Address.java                      Dirección reutilizable
    ├── Procedure.java                    Procedimiento
    ├── Allergy.java                      Alergia
    ├── SexCode.java                      Códigos M/F/O/U
    ├── DischargeReportRepository.java    Puerto de persistencia
    ├── InMemoryDischargeReportRepository.java
    ├── DischargeReportService.java       Reglas de negocio
    ├── DischargeReportController.java    Capa HTTP
    ├── DischargeReportMapper.java        Dominio ↔ DTO
    ├── dto/
    │   ├── DischargeReportRequest.java
    │   ├── DischargeReportResponse.java
    │   ├── DischargeReportSummaryResponse.java
    │   ├── DocumentDataRequest.java / DocumentDataResponse.java
    │   ├── IssuingInstitutionRequest.java / IssuingInstitutionResponse.java
    │   ├── PatientDataRequest.java / PatientDataResponse.java
    │   ├── CareProcessRequest.java / CareProcessResponse.java
    │   ├── AddressRequest.java / AddressResponse.java
    │   ├── ProcedureRequest.java / ProcedureResponse.java
    │   └── AllergyRequest.java / AllergyResponse.java
    └── fhir/
        ├── FhirBundleMapper.java         DischargeReport → Bundle R5
        ├── FhirDischargeReportRepository.java
        ├── FhirCodeSystems.java
        └── FhirReferences.java
```

La separación dominio / DTO es deliberada: `DischargeReport` puede cambiar
cuando cambie la base de datos, pero `DischargeReportResponse` mantiene estable
el contrato HTTP que consumen otros centros.

## Convenciones del API

- **Versionado en la ruta** (`/api/v1`). Los cambios incompatibles van a
  `/api/v2`, nunca se rompe la v1 en caliente.
- **JSON anidado por secciones**: `document`, `issuingInstitution`, `patient` y
  `careProcess`. No se usan prefijos planos.
- **Clases y claves en inglés**; la documentación funcional se mantiene en
  español.
- **Errores RFC 9457**. Cualquier error de negocio o validación devuelve
  `application/problem+json` con `title`, `detail`, `status` e `instance`, más
  un array `errors` cuando es validación.
  *Pendiente (fase 1):* normalizar también los errores de conversión (UUID,
  enums o JSON mal formado), 405, 415 y rutas inexistentes, que hoy usan el
  formato por defecto de Spring.
- **Validación declarativa** con Jakarta Validation; los mensajes están en
  español y viajan al cliente.
- **Paginación por query params** con `PageResponse`, sin acoplar el contrato
  a las clases de Spring Data.
- **Fechas ISO 8601**: `reportDateTime` se recibe como `OffsetDateTime` con
  offset; `birthDate` se recibe como `LocalDate` (`yyyy-MM-dd`).

## Seguridad

> **Aviso:** el API contiene datos personales y clínicos de categoría especial
> (RGPD, artículo 9). La configuración actual es solo para desarrollo local.

Ahora mismo `SecurityConfig` deja la aplicación stateless, sin CSRF y sin
formulario de login, que es lo correcto para un API. Pero `/api/**` está en
`permitAll()` y Actuator está abierto, incluido `/actuator/metrics`. **No
despliegues esta versión con datos reales.**

Mientras no exista autenticación:

- Usa únicamente datos sintéticos en pruebas, README y `requests.http`.
- No registres cuerpos de petición ni de respuesta con datos de pacientes.
- No publiques el API en una red accesible sin TLS.
- No reutilices los ficheros de ejemplo con datos reales.

Antes de producción, como mínimo:

1. Cambiar `permitAll()` por `.authenticated()` y añadir el proveedor de
   identidad (JWT de un emisor OIDC o una API key interna).
2. Exigir TLS y restringir CORS a los orígenes necesarios.
3. Añadir autorización por rol y auditoría de accesos.
4. Aplicar minimización de datos, cifrado en reposo y política de retención.
5. Restringir `/actuator/metrics` o moverlo al puerto de management.

Con JWT de un emisor OIDC:

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
```

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://tu-proveedor/realms/mi-realm
```

```java
http.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
```

La contraseña que aparece en el log al arrancar (`Using generated security
password`) es la del usuario por defecto de Spring Security; no se usa porque
basic y form login están deshabilitados.

## Pasar a base de datos

El repositorio es una interfaz, así que el cambio queda acotado:

1. Añade `spring-boot-starter-data-jpa` y el driver (por ejemplo PostgreSQL).
2. Crea `JpaDischargeReportRepository implements DischargeReportRepository`.
3. Convive con `FhirDischargeReportRepository`: el perfil `fhir` activa la
   implementación FHIR y `!fhir` mantiene la de memoria. Ajusta los perfiles
   para que solo haya un bean activo por entorno; si no, el arranque fallará
   por ambigüedad.

Sin JPA, `JdbcClient` (incluido en Spring Boot) es una opción más ligera si las
consultas son sencillas.

## Docker

```bash
docker build -t healthsem-api:0.0.1 .
docker run --rm -p 8080:8080 healthsem-api:0.0.1
```

El `Dockerfile` es multi-stage: compila con JDK y ejecuta con JRE sobre un
usuario sin privilegios.

## Estado del proyecto

**Fase 0 (higiene y base) completada:**

- Paquete base `com.health.healthsem`, `groupId` `com.health`, artefacto
  `healthsem-api`, aplicación y metadatos renombrados.
- Material local de trabajo (`doc/conversacion1.docx` y `nosube/`) fuera del
  control de versiones y del contexto Docker.
- `mvnw` marcado como ejecutable; chequeo SHA-256 del wrapper de Maven.
- Dependencias de test simplificadas; Maven Enforcer y Spotless añadidos.
- CI básica con GitHub Actions.

**Migración de dominio completada:**

- Recurso de ejemplo heredado del esqueleto eliminado y sustituido por
  `DischargeReport`.
- Contrato anidado en inglés, validación de secciones y listas normalizadas.
- Endpoints, OpenAPI, `requests.http`, README y pruebas de integración
  actualizados con datos sintéticos.

**Integración FHIR R5 en curso:**

- Dependencia HAPI FHIR añadida y perfil `fhir` que sustituye el repositorio en
  memoria.
- `FhirBundleMapper` construye el Bundle `transaction` con `Composition`,
  `Patient`, `Organization`, `Practitioner`, `Encounter`, `Condition`,
  `Procedure`, `AllergyIntolerance` y `MedicationStatement`.
- `FhirServerClient` envía el Bundle a `app.fhir.server-url`, registra la
  respuesta y el API devuelve `201`, `502` o `503` según el resultado.
- Pendiente: operaciones de lectura y escritura bajo el perfil `fhir`.

**Pendiente:** contrato de errores, normalización de entrada, persistencia,
seguridad/observabilidad y documentación de las fases 1–4.

> El paquete base del proyecto es `com.health.healthsem` y el `groupId` es
> `com.health`.

## Checklist antes de publicar el API

- [ ] Sustituir el repositorio en memoria por persistencia real
- [x] Enviar el Bundle al servidor FHIR en el perfil `fhir`
- [ ] Completar lectura y escritura del repositorio `fhir`
- [ ] Normalizar los errores de conversión, 405, 415 y rutas inexistentes
- [ ] Activar autenticación y autorización en `SecurityConfig`
- [ ] Exigir TLS y fijar CORS a los orígenes necesarios
- [ ] Añadir auditoría de accesos y cifrado en reposo
- [ ] Restringir `/actuator/metrics` o moverlo al puerto de management
- [ ] Revisar que logs y trazas no contienen datos de pacientes
- [ ] Desactivar Swagger UI en producción si el API no es público
      (`springdoc.swagger-ui.enabled=false`)
- [ ] Publicar el contrato OpenAPI junto a cada versión
- [ ] Configurar límites de rate limiting en el gateway o en la app
- [ ] Acordar con los consumidores la política de deprecación de la v1
