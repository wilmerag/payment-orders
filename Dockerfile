# Etapa 1: Compilación
FROM maven:3.9-eclipse-temurin-17 AS builder

# Establece el directorio de trabajo
WORKDIR /build

# Copia los archivos de configuración de Maven
COPY pom.xml .
#COPY checkstyle.xml .
#COPY spotbugs-exclude.xml .

# Copia el código fuente
COPY src ./src

# Compila el proyecto con Maven
RUN mvn clean package -Dcheckstyle.skip=true -Dspotbugs.skip=true -DskipTests

# Etapa 2: Imagen de ejecución
FROM eclipse-temurin:17-jre-alpine

# Establece el directorio de trabajo
WORKDIR /app

# Copia el JAR compilado desde la etapa de build
COPY --from=builder /build/target/payment-order-service-1.0.0-SNAPSHOT.jar app.jar

# Define variables de entorno con valores por defecto
ENV DB_HOST=postgres
ENV DB_PORT=5432
ENV DB_NAME=postgres
ENV DB_SCHEMA=paymentorder
ENV DB_USERNAME=postgres
ENV DB_PASSWORD=postgres

# Expone el puerto de la aplicación
EXPOSE 8080

# Comando para ejecutar la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]
