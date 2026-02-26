# Resumen del proyecto

## 1) Contexto inicial

Revisé el archivo PaymentOrderService.wsdl, que contiene los siguientes elementos:
Tipos:
- SubmitPaymentOrderRequest: externalId, debtorIban, creditorIban, amount (decimal), currency, remittanceInfo (opcional), requestedExecutionDate (date).
- SubmitPaymentOrderResponse:  paymentOrderId, status.
- GetPaymentOrderStatusRequest :paymentOrderId
- GetPaymentOrderStatusResponsepaymentOrderId, status, lastUpdate
PortTypes:
- SubmitPaymentOrder: (input/output)
- GetPaymentOrderStatus: (input/output).

Bindings: PaymentOrderBinding con las acciones submit y status.
Service/Port:
- PaymentOrderService → PaymentOrderPort

También revisé los archivos GetPaymentOrderStatusRequest.xml, GetPaymentOrderStatusResponse.xml, SubmitPaymentOrderRequest.xml, SubmitPaymentOrderResponse.xml y postman_collection.json.

En base a esta revisión creé el archivo “openAPI.yml”, con la ayuda de AI y utilizando el archivo PaymentOrderService.wsdl, pero este archivo (openAPI.yml) no iba a satisfacer las necesidades de la prueba que para mí están plasmadas en el archivo postman_collection.json, por lo que utilizando AI, añadí el microservicio GET “/payment-initiation/payment-orders/{id}”.
También modifiqué el cuerpo del request de la operación POST /payment-initiation/payment-orders, para que contenga la estructura indicada en el archivo postman_collection.json.

Además, modifique el body del response del microservicio GET “/payment-initiation/payment-orders/{id}”, para que además del id del registro devuelva la información con la que fue creado, a continuación detallo un ejemplo:
```json
    {
        "id": "PO-9E715331",
        "externalId": "EXT-7",
        "debtorAccount": {
        "iban": "EC12DEBTOR"
        },
        "creditorAccount": {
        "iban": "EC98CREDITOR"
        },
        "instructedAmount": {
        "amount": 150.75,
        "currency": "USD"
        },
        "description": "Factura 001-1230",
        "status": "PENDING",
        "statusDate": "2026-02-26T20:59:17.604619"
    }
```

## 2) Pasos para la ejecución del servicio de manera local y con Docker

### 2.1 Prerrequisitos

- Acceso a Internet
- Docker
- Maven
- Java 17
- IDE o cliente SQL para consultas a PostgreSQL


### 2.2 Ejecución local

1. Inicializar PostgreSQL:
   - Windows: `./docker/init-postgres.bat postgres postgres postgres paymentorder postgres`
   - Linux: `./docker/init-postgres.sh postgres postgres postgres paymentorder postgres`
2. Compilar:
   - Sin tests (rápido): `mvn clean package -Dcheckstyle.skip=true -Dspotbugs.skip=true -DskipTests`
   - Con validaciones de calidad: `mvn clean package`
3. Ejecutar la aplicación:
   - `java -jar target/payment-order-service-1.0.0-SNAPSHOT.jar --spring.datasource.url="jdbc:postgresql://localhost:5432/postgres?currentSchema=paymentorder" --spring.datasource.username="postgres" --spring.datasource.password="postgres"`

4. Probar con Postman importando `postman_collection.json`.

### 2.3 Ejecución con Docker

1. Asegurar que no existan conflictos con contenedores/puertos previos de PostgreSQL.
2. Levantar servicios:
   - `docker-compose up -d`
3. Probar endpoints con `postman_collection.json`.

## 3) Uso de IA en el proceso

Se utilizó IA para acelerar la generación y refinamiento del proyecto, incluyendo prompts para:

- Construcción del servicio con arquitectura hexagonal.
- Configuración Java 17 + Maven.
- Persistencia con JPA y PostgreSQL.
- Pruebas (JUnit 5, AssertJ, Mockito, integración con WebTestClient/Testcontainers).
- Manejo de errores con RFC 7807.
- Controles de calidad con JaCoCo, Checkstyle y SpotBugs.
- Mappers DTO ↔ entidad/dominio.

Un ejemplo de prompt es el siguiente:
```
   Generar un proyecto spring-boot con webflux y arquitectura hexagonal basándose en el archivo  openapi.yaml, el proyecto debe tener java 17, maven, Persistencia con JPA para Postgres y Testcontainers, RFC 7807 (application/problem+json) para manejo de errores. Se debe utilizar para las clases de prueba JUnit 5, AssertJ, Mockito, y pruebas de integración con WebTestClient. También se debe incluir JaCoCo, Checkstyle, y SpotBugs para control de calidad.  Generar clases mapping para transformar de DTO a Entity y viceversa.
```

Al ejecutar ese prompt en copilot utilizando el modelo “GPT-5.4_Codex”, obtuve la respuesta guardada en el archivo “04_generacionProyectoSpringBoot.md”.

Un fragmento de lo generado con el prompt anterior es:
```
         ## 🔧 Archivos de Configuración

         ### pom.xml
         Configuración Maven completa con:
         - Dependencias de Spring Boot WebFlux y R2DBC
         - Dependencias de testing (JUnit 5, Mockito, AssertJ, Testcontainers)
         - Plugins de calidad (JaCoCo, Checkstyle, SpotBugs)
         - Perfil `integration-tests` para pruebas con Docker
         - Propiedad `skipIntegrationTests=true` por defecto

```


Se documentaron resultados y prompts en los entregables del proyecto (carpetas y archivos de apoyo como `ai/` y documentos de generación).


# 4 - Detalles técnicos del proyecto

## 4.1. Resumen técnico

- **Proyecto:** `payment-order-service`
- **Versión:** `1.0.0-SNAPSHOT`
- **Lenguaje:** Java 17
- **Framework principal:** Spring Boot 3.2.2
- **Estilo arquitectónico:** Hexagonal (Ports & Adapters)
- **Base de datos:** PostgreSQL
- **Objetivo funcional:** Exponer APIs para crear y consultar órdenes de pago con soporte de **idempotencia**.

---

## 4.2. Arquitectura y diseño

### 4.2.1 Capas principales

1. **Inbound adapter (Web):**
   - Controlador REST: `PaymentOrderController`
   - DTOs de entrada/salida y mappers web
2. **Application layer:**
   - `PaymentOrderService`
   - `IdempotencyService`
3. **Domain layer:**
   - Modelos: `PaymentOrder`, `IdempotencyRecord`, `PaymentOrderStatus`
   - Excepciones de dominio
   - Puertos de entrada/salida (`port.in`, `port.out`)
4. **Outbound adapter (Persistence):**
   - Adaptadores JPA para persistencia de órdenes e idempotencia
   - Repositorios Spring Data

### 4.2.2 Patrón Ports & Adapters

- Casos de uso definidos en `domain.port.in`:
  - `SubmitPaymentOrderUseCase`
  - `GetPaymentOrderUseCase`
  - `GetPaymentOrderStatusUseCase`
- Persistencia abstraída en `domain.port.out`:
  - `PaymentOrderPersistencePort`
  - `IdempotencyPersistencePort`

Esto permite desacoplar la lógica de negocio de detalles de infraestructura.

---

## 4.3. Stack y dependencias

### 4.3.1 Dependencias runtime

- `spring-boot-starter-web`
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-validation`
- `postgresql` (driver JDBC)
- `jackson-datatype-jsr310`
- `lombok`

### 4.3.2 Dependencias de testing

- `spring-boot-starter-test`
- `assertj-core`
- `mockito-core`
- `testcontainers`, `testcontainers-junit-jupiter`, `testcontainers-postgresql`

### 4.3.3 Calidad y build

- JaCoCo (cobertura)
- Checkstyle
- SpotBugs
- Maven Surefire (unit tests)
- Maven Failsafe (integration tests)

---

## 4.4. API REST

### 4.4.1 Base path

`/payment-initiation/payment-orders`

### 4.4.2 Endpoints

#### POST `/payment-initiation/payment-orders`
Crea una orden de pago con control de idempotencia.

- Header requerido:
  - `Idempotency-Key`
- Código exitoso:
  - `201 Created`

Request (ejemplo):

```json
{
  "externalReference": "EXT-12345",
  "debtorAccount": { "iban": "ES9121000418450200051332" },
  "creditorAccount": { "iban": "ES3000184502000001234567" },
  "instructedAmount": { "amount": 120.50, "currency": "EUR" },
  "remittanceInformation": "Factura 2026-02",
  "requestedExecutionDate": "2026-03-01"
}
```

Response (ejemplo):

```json
{
  "id": "PO-AB12CD34",
  "externalId": "EXT-12345",
  "status": "PENDING",
  "statusDate": "2026-02-26T10:25:00"
}
```

#### GET `/payment-initiation/payment-orders/{id}`
Retorna detalle completo de la orden.

- Código exitoso:
  - `200 OK`

#### GET `/payment-initiation/payment-orders/{id}/status`
Retorna solo estado y última actualización.

- Código exitoso:
  - `200 OK`

---

## 4.5. Validaciones de entrada

En `SubmitPaymentOrderRequestDTO`:

- `externalReference`: requerido, máximo 100 caracteres
- `debtorAccount`: requerido
- `creditorAccount`: requerido
- `instructedAmount`: requerido
- `remittanceInformation`: máximo 500 caracteres
- `requestedExecutionDate`: requerida

---

## 4.6. Idempotencia

### 4.6.1 Reglas implementadas

- Se exige `Idempotency-Key` en el POST.
- Formato válido de clave:
  - No vacía
  - Máx. 255 caracteres
  - Solo `[a-zA-Z0-9_-]`
- Se calcula hash SHA-256 (Base64) del body serializado.
- Si la clave existe y el hash coincide:
  - Se devuelve la orden ya creada (reintento seguro).
- Si la clave existe y el hash difiere:
  - Error de conflicto de idempotencia.
- TTL de registros de idempotencia:
  - 24 horas.

### 4.6.2 Códigos de error relacionados

- `400 Bad Request`: clave inválida
- `422 Unprocessable Entity`: misma clave con payload distinto

---

## 4.7. Modelo de datos

### 4.7.1 Tabla `payment_orders`

Campos principales:

- `payment_order_id` (PK)
- `external_id` (único)
- `debtor_iban`
- `creditor_iban`
- `amount`
- `currency`
- `remittance_info`
- `requested_execution_date`
- `status`
- `last_update`
- `created_at`

Índices relevantes:

- `external_id`
- `status`
- `requested_execution_date`
- `created_at`

### 4.7.2 Tabla `idempotency_records`

Campos principales:

- `idempotency_key` (PK)
- `payment_order_id`
- `request_hash`
- `created_at`
- `expires_at`

Índices relevantes:

- `expires_at`
- `payment_order_id`

---

## 4.8. Configuración y variables de entorno

Desde `application.yml`:

- Puerto aplicación: `8080`
- Datasource PostgreSQL configurable por variables:
  - `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_SCHEMA`, `DB_USERNAME`, `DB_PASSWORD`
- JPA:
  - `ddl-auto: validate`
  - `open-in-view: false`
- Endpoints de gestión expuestos:
  - `health`, `info`, `metrics`

---

## 4.9. Estrategia de pruebas

### 4.9.1 Unit tests

Cobertura por capas:

- Dominio (`domain/model`, `domain/exception`)
- Aplicación (`application/service`)
- Web (`adapter/in/web` DTOs, mapper, exception handler, controller)
- Persistencia (`adapter/out/persistence`, mappers, entities)

### 4.9.2 Integration tests

- Tests de integración para controller y servicios
- Uso de **Testcontainers** con PostgreSQL en `application-test.yml`

---

## 4.10. Build, ejecución local y Docker

### 4.10.1 Maven

- Build:
  - `mvn clean package`
- Unit tests:
  - `mvn test`
- Integration tests:
  - `mvn verify -DskipIntegrationTests=false`

### 4.10.2 Docker

- `Dockerfile` multi-stage:
  - Build con Maven + Temurin 17
  - Runtime con `eclipse-temurin:17-jre-alpine`
- `docker-compose.yml` levanta:
  - `postgres` (15-alpine)
  - `payment-order-service`

---

## 4.11. Manejo de errores

Existe `GlobalExceptionHandler` con respuestas RFC 7807 (`application/problem+json`) para:

- Orden no encontrada (`404`)
- Orden duplicada por `externalId` (`409`)
- Conflicto de idempotencia (`422`)
- Idempotency key inválida (`400`)
- Validaciones (`400`)
- Error no controlado (`500`)

---

## 4.12. Observaciones técnicas

- El repositorio de persistencia se llama `PaymentOrderR2dbcRepository`, pero implementa `JpaRepository` (nombre no bloqueante, pero podría inducir confusión).
- El identificador de orden se genera como `PO-XXXXXXXX` usando UUID truncado (8 caracteres en mayúsculas).

---

## 4.13. Estructura de carpetas (alto nivel)

- `src/main/java/com/bank/payment/adapter/in/web`: API REST
- `src/main/java/com/bank/payment/application/service`: casos de uso
- `src/main/java/com/bank/payment/domain`: dominio y puertos
- `src/main/java/com/bank/payment/adapter/out/persistence`: persistencia
- `src/main/resources`: configuración y schema
- `src/test/java`: pruebas unitarias e integración
