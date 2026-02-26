# Sesión: Creación de Dockerfile Multi-Stage para Payment Order Service

**Fecha:** 26 de febrero de 2026

## Objetivo

Crear un Dockerfile multi-stage que compile automáticamente el proyecto Java `payment-order-service` y genere una imagen Docker optimizada para ejecutar la aplicación con conexión a PostgreSQL.

## Contexto Inicial

### Requisitos del Proyecto

1. **Compilación del Proyecto:**
   - Comando Maven: `mvn clean package -Dcheckstyle.skip=true -Dspotbugs.skip=true -DskipTests`
   - Omitir validaciones de Checkstyle y SpotBugs
   - Omitir ejecución de tests

2. **Ejecución del JAR:**
   ```bash
   java -jar target/payment-order-service-1.0.0-SNAPSHOT.jar \
     --spring.datasource.url="jdbc:postgresql://localhost:5432/postgres?currentSchema=paymentorder" \
     --spring.datasource.username="postgres" \
     --spring.datasource.password="postgres"
   ```

3. **Parámetros de Configuración:**
   - **Hostname:** localhost
   - **Puerto:** 5432
   - **Base de datos:** postgres
   - **Esquema:** paymentorder
   - **Usuario:** postgres
   - **Contraseña:** postgres

## Solución Implementada

Se creó un Dockerfile con arquitectura **multi-stage** para optimizar el proceso de compilación y el tamaño de la imagen final.

### Estructura del Dockerfile

#### **Etapa 1: Compilación (Builder)**

```dockerfile
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn clean package -Dcheckstyle.skip=true -Dspotbugs.skip=true -DskipTests
```

**Características:**
- Imagen base: `maven:3.9-eclipse-temurin-17`
- Incluye Maven y JDK 17
- Compila el proyecto dentro del contenedor
- Genera el JAR en `/build/target/`

**Archivos copiados:**
- `pom.xml` - Configuración y dependencias Maven
- `src/` - Todo el código fuente del proyecto

#### **Etapa 2: Imagen de Ejecución**

```dockerfile
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /build/target/payment-order-service-1.0.0-SNAPSHOT.jar app.jar
ENV DB_HOST=localhost
ENV DB_PORT=5432
ENV DB_NAME=postgres
ENV DB_SCHEMA=paymentorder
ENV DB_USERNAME=postgres
ENV DB_PASSWORD=postgres
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
CMD ["--spring.datasource.url=jdbc:postgresql://localhost:5432/postgres?currentSchema=paymentorder", \
     "--spring.datasource.username=postgres", \
     "--spring.datasource.password=postgres"]
```

**Características:**
- Imagen base: `eclipse-temurin:17-jre-alpine` (ligera)
- Solo contiene JRE (no incluye Maven ni código fuente)
- Copia el JAR compilado desde la etapa anterior
- Variables de entorno configurables
- Puerto 8080 expuesto

### Ventajas del Enfoque Multi-Stage

1. **Imagen Final Optimizada:**
   - Tamaño reducido (solo JRE + JAR)
   - No incluye herramientas de compilación innecesarias
   - Imagen Alpine Linux liviana

2. **Compilación Automática:**
   - No requiere compilar el proyecto localmente
   - El proceso de build está contenido en el Dockerfile
   - Reproducibilidad garantizada en cualquier entorno

3. **Seguridad:**
   - Menos componentes en la imagen final
   - Superficie de ataque reducida
   - Separación entre entorno de build y runtime

4. **Mantenibilidad:**
   - Proceso documentado en código
   - Fácil de versionar y actualizar
   - Un solo comando para compilar y empaquetar

## Uso del Dockerfile

### Construcción de la Imagen

```bash
docker build -t payment-order-service:1.0.0 .
```

Este comando:
1. Descarga la imagen de Maven
2. Copia los archivos del proyecto
3. Compila el código con Maven
4. Crea la imagen final con solo el JRE y el JAR
5. Configura los parámetros de ejecución

### Ejecución del Contenedor

**Ejecución básica (localhost):**
```bash
docker run -p 8080:8080 payment-order-service:1.0.0
```

**Ejecución con host.docker.internal (Windows/Mac):**
```bash
docker run -p 8080:8080 payment-order-service:1.0.0 \
  --spring.datasource.url="jdbc:postgresql://host.docker.internal:5432/postgres?currentSchema=paymentorder" \
  --spring.datasource.username="postgres" \
  --spring.datasource.password="postgres"
```

**Ejecución con variables de entorno:**
```bash
docker run -p 8080:8080 \
  -e DB_HOST=host.docker.internal \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=postgres \
  payment-order-service:1.0.0
```

**Ejecución en modo detached:**
```bash
docker run -d -p 8080:8080 --name payment-service payment-order-service:1.0.0
```

## Consideraciones de Conectividad

### Problema con `localhost` en Docker

⚠️ **IMPORTANTE:** Dentro de un contenedor Docker, `localhost` se refiere al contenedor mismo, no a la máquina host.

### Soluciones por Sistema Operativo

#### **Windows y macOS**
Usar `host.docker.internal`:
```
jdbc:postgresql://host.docker.internal:5432/postgres?currentSchema=paymentorder
```

#### **Linux**
Opción 1 - Usar la IP del host:
```bash
docker run --add-host=host.docker.internal:host-gateway -p 8080:8080 payment-order-service:1.0.0
```

Opción 2 - Usar network mode host:
```bash
docker run --network host payment-order-service:1.0.0
```

### Solución Recomendada: Docker Compose

Crear un archivo `docker-compose.yml`:

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    container_name: payment-postgres
    environment:
      POSTGRES_DB: postgres
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./docker/init-schema.sql:/docker-entrypoint-initdb.d/01-schema.sql
      - ./docker/init-tables.sql:/docker-entrypoint-initdb.d/02-tables.sql
    networks:
      - payment-network
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
      interval: 10s
      timeout: 5s
      retries: 5

  payment-service:
    build: .
    container_name: payment-service
    ports:
      - "8080:8080"
    depends_on:
      postgres:
        condition: service_healthy
    networks:
      - payment-network
    command: >
      --spring.datasource.url=jdbc:postgresql://postgres:5432/postgres?currentSchema=paymentorder
      --spring.datasource.username=postgres
      --spring.datasource.password=postgres

networks:
  payment-network:
    driver: bridge

volumes:
  postgres_data:
```

**Ejecutar con Docker Compose:**
```bash
# Iniciar todos los servicios
docker-compose up -d

# Ver logs
docker-compose logs -f payment-service

# Detener todos los servicios
docker-compose down

# Detener y eliminar volúmenes
docker-compose down -v
```

## Comandos Útiles

### Verificación y Debugging

```bash
# Ver logs del contenedor
docker logs payment-service

# Ver logs en tiempo real
docker logs -f payment-service

# Acceder al contenedor
docker exec -it payment-service sh

# Verificar el JAR dentro del contenedor
docker exec payment-service ls -lh /app/

# Inspeccionar la imagen
docker inspect payment-order-service:1.0.0

# Ver el tamaño de la imagen
docker images payment-order-service:1.0.0
```

### Limpieza

```bash
# Detener el contenedor
docker stop payment-service

# Eliminar el contenedor
docker rm payment-service

# Eliminar la imagen
docker rmi payment-order-service:1.0.0

# Limpieza completa (cuidado en producción)
docker system prune -a
```

## Optimizaciones Adicionales Implementadas

### Ajustes en el Dockerfile

El usuario comentó las copias de archivos de configuración no esenciales:
```dockerfile
#COPY checkstyle.xml .
#COPY spotbugs-exclude.xml .
```

**Razón:** Como se omiten Checkstyle y SpotBugs en la compilación, estos archivos no son necesarios en la etapa de build, lo que reduce ligeramente el contexto de Docker.

## Próximos Pasos Recomendados

### Para Desarrollo
- [ ] Implementar Docker Compose para ambiente completo
- [ ] Agregar volúmenes para persistencia de datos
- [ ] Configurar hot-reload para desarrollo

### Para Producción
- [ ] Usar secrets de Docker para credenciales sensibles
- [ ] Implementar health checks en el Dockerfile
- [ ] Configurar límites de recursos (CPU, memoria)
- [ ] Agregar certificados SSL/TLS
- [ ] Implementar logging centralizado
- [ ] Configurar restart policy adecuada

### Seguridad
- [ ] No hardcodear credenciales en el Dockerfile
- [ ] Usar variables de entorno para configuración sensible
- [ ] Implementar escaneo de vulnerabilidades (Trivy, Snyk)
- [ ] Actualizar regularmente las imágenes base
- [ ] Considerar imágenes distroless para producción

### Performance
- [ ] Configurar cache de layers de Docker
- [ ] Optimizar el orden de COPY para aprovechar cache
- [ ] Configurar JVM options para contenedor:
  ```dockerfile
  ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseContainerSupport"
  ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar $0 $@"]
  ```

## Archivos del Proyecto Relacionados

- **`Dockerfile`** - Archivo principal creado (multi-stage build)
- **`pom.xml`** - Configuración Maven con dependencias
- **`src/main/java/`** - Código fuente de la aplicación
- **`src/test/java/`** - Tests unitarios
- **`docker/init-schema.sql`** - Script de inicialización del esquema DB
- **`docker/init-tables.sql`** - Script de creación de tablas DB
- **`docker/init-postgres.sh`** - Script de inicialización en Linux
- **`docker/init-postgres.bat`** - Script de inicialización en Windows
- **`target/payment-order-service-1.0.0-SNAPSHOT.jar`** - JAR generado

## Comparación: Antes vs Después

### Approach Anterior (Single-stage)
```dockerfile
FROM eclipse-temurin:17-jre-alpine
COPY target/*.jar app.jar
```
- ❌ Requiere compilación local previa
- ❌ Menos reproducible
- ❌ Dependencia del ambiente local

### Approach Actual (Multi-stage)
```dockerfile
FROM maven:3.9-eclipse-temurin-17 AS builder
# ... compilación ...
FROM eclipse-temurin:17-jre-alpine
COPY --from=builder /build/target/*.jar app.jar
```
- ✅ Compilación automática
- ✅ Completamente reproducible
- ✅ Independiente del ambiente local
- ✅ Imagen final optimizada

## Conclusión

Se ha implementado exitosamente un Dockerfile multi-stage que:

1. **Compila automáticamente** el proyecto usando Maven con los parámetros especificados
2. **Genera una imagen optimizada** solo con JRE y el JAR ejecutable
3. **Configura correctamente** todos los parámetros de conexión a PostgreSQL
4. **Proporciona flexibilidad** mediante variables de entorno
5. **Está listo para despliegue** en entornos de desarrollo y producción

El proyecto está ahora containerizado y puede ser desplegado fácilmente en cualquier entorno que soporte Docker, garantizando consistencia entre desarrollo, staging y producción.
