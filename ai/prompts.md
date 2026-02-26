# Prompts utilizados

## 1) Generar el archivo `openapi.yml` (`01_promptsGeneracionOpenAPI.md`)

Generar un archivo OpenAPI versión 3.0, en base a los archivos `PaymentOrderService.wsdl`, `SubmitPaymentOrderResponse.xml`, `GetPaymentOrderStatusRequest.xml`, `GetPaymentOrderStatusResponse.xml` y `SubmitPaymentOrderRequest.xml`.

El archivo OpenAPI debe contener los siguientes microservicios:

- `POST /payment-initiation/payment-orders` — Initiate una orden de pago.
- `GET /payment-initiation/payment-orders/{id}` — Retrieve la orden de pago.
- `GET /payment-initiation/payment-orders/{id}/status` — Retrieve status de la orden.

## 2) PostgreSQL (`02_generacionScriptBaseDeDatos.md`)

Generar un script de creación de base de datos PostgreSQL en base al archivo `openapi.yaml`; debe contener sentencias para eliminar todos los objetos que se creen.

## 3) Generar el código del proyecto (`03_generacionProyectoSpringBoot.md`)

Generar un proyecto Spring Boot con WebFlux y arquitectura hexagonal basándose en el archivo `openapi.yaml`.

Requisitos del proyecto:

- Java 17.
- Maven.
- Persistencia con JPA para PostgreSQL y Testcontainers.
- RFC 7807 (`application/problem+json`) para manejo de errores.
- Pruebas con JUnit 5, AssertJ, Mockito y pruebas de integración con WebTestClient.
- JaCoCo, Checkstyle y SpotBugs para control de calidad.
- Clases de mapping para transformar de DTO a Entity y viceversa.

## 4) Idempotencia en el proyecto (`04_idempotencia_IA.md`)

Añadir idempotencia en el microservicio `POST /payment-initiation/payment-orders`.

## 5) Generación de pruebas unitarias (`05_generacionPruebasUnitariasIntegracion.md`)

Prompt inicial: “Crea pruebas unitarias para alcanzar una cobertura del 90% en el proyecto”.

Se hicieron varios ajustes, reflejados en el archivo `05_generacionPruebasUnitariasIntegracion.md`.

## 6) Correcciones de calidad (`06_correccion_calidad.md`)

Corregir los issues de Checkstyle y SpotBugs reportados por el comando `mvn verify`.

## 7) Creación archivo Dockerfile (`07_creacionArchivoDockerfile.md`)

Crea un archivo Dockerfile para crear una imagen del JAR del proyecto, compilando el contenido con el comando:

`mvn clean package -Dcheckstyle.skip=true -Dspotbugs.skip=true -DskipTests`

El JAR recibe como parámetros nombre de la base de datos, usuario, clave y esquema. El `hostname` debe ser `localhost`.

El JAR se ejecuta correctamente con:

`java -jar target/payment-order-service-1.0.0-SNAPSHOT.jar --spring.datasource.url="jdbc:postgresql://localhost:5432/postgres?currentSchema=paymentorder" --spring.datasource.username="postgres" --spring.datasource.password="postgres"`

Considerar esos parámetros para crear el archivo.

## 8) Generación del archivo Docker `docker-compose.yml` (`08_creacion_docker_compose.md`)

Crear un archivo `docker-compose.yml` para bajar la imagen de PostgreSQL y ejecutar esa imagen con parámetros de base de datos, usuario, clave y esquema.

Se usarán los scripts:

- `docker/init-schema.sql`
- `docker/init-tables.sql`

También se debe incluir el archivo Dockerfile.

Tanto para el contenedor de PostgreSQL como para el Dockerfile, se deben usar estos valores:

- `DB_NAME=postgres`
- `DB_USER=postgres`
- `DB_PASSWORD=postgres`
- `DB_SCHEMA=paymentorder`

