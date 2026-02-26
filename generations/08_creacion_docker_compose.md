# Sesión: Configuración de Docker Compose para PostgreSQL y Aplicación Java

**Fecha:** 26 de Febrero, 2026

## Objetivo

Crear un archivo Docker Compose para automatizar el despliegue de:
1. Base de datos PostgreSQL con configuración específica
2. Aplicación Java (Payment Order Service)
3. Inicialización automática de la base de datos con scripts SQL

## Parámetros de Configuración

Los siguientes valores fueron establecidos para la configuración:

```
DB_NAME=postgres
DB_USER=postgres
DB_PASSWORD=postgres
DB_SCHEMA=paymentorder
```

## Archivos Creados

### 1. docker-compose.yml

Se creó el archivo principal de orquestación de contenedores con dos servicios:

#### Servicio PostgreSQL
- **Imagen:** postgres:15-alpine
- **Contenedor:** payment-order-postgres
- **Puerto:** 5432
- **Variables de entorno:**
  - POSTGRES_DB=postgres
  - POSTGRES_USER=postgres
  - POSTGRES_PASSWORD=postgres
  - DB_SCHEMA=paymentorder
- **Volúmenes:**
  - Persistencia de datos: `postgres-data`
  - Scripts de inicialización montados desde `./docker/`
- **Healthcheck:** Configurado para verificar que PostgreSQL esté listo
- **Scripts de inicialización:**
  - `init-db.sh`: Script principal de procesamiento
  - `init-schema.sql`: Creación del esquema
  - `init-tables.sql`: Creación de tablas

#### Servicio Payment Order Service
- **Build:** Desde Dockerfile en el directorio raíz
- **Contenedor:** payment-order-service
- **Puerto:** 8080
- **Variables de entorno:**
  - DB_HOST=postgres
  - DB_PORT=5432
  - DB_NAME=postgres
  - DB_SCHEMA=paymentorder
  - DB_USERNAME=postgres
  - DB_PASSWORD=postgres
- **Dependencia:** Espera a que PostgreSQL esté healthy antes de iniciar
- **Comando:** Ejecuta Spring Boot con la configuración de base de datos

### 2. docker/init-db.sh

Script shell que se ejecuta automáticamente durante la inicialización de PostgreSQL:

**Funcionalidades:**
- Lee las variables de entorno del contenedor
- Procesa los templates SQL reemplazando los placeholders:
  - `__DB_NAME__` → postgres
  - `__SCHEMA_NAME__` → paymentorder
  - `__OWNER__` → postgres
- Ejecuta los scripts SQL procesados en orden:
  1. Creación del esquema
  2. Creación de tablas

**Placeholders reemplazados:**
- En `init-schema.sql`: `__DB_NAME__`, `__SCHEMA_NAME__`, `__OWNER__`
- En `init-tables.sql`: `__SCHEMA_NAME__`

### 3. docker/prepare-init-scripts.bat

Script batch para Windows que prepara los scripts de inicialización localmente (opcional, para testing).

### 4. DOCKER-COMPOSE-README.md

Documentación completa que incluye:
- Instrucciones de uso
- Comandos para iniciar/detener servicios
- Comandos para ver logs
- Troubleshooting
- Comandos útiles para gestión de contenedores

## Modificaciones Realizadas

### Dockerfile

Se actualizó el archivo Dockerfile existente:

**Cambio realizado:**
- Variable `DB_HOST` cambiada de `localhost` a `postgres`
- Eliminado el CMD con parámetros hardcodeados
- Los parámetros ahora se pasan desde docker-compose.yml

**Motivo:** 
En Docker Compose, los servicios se comunican por nombre de servicio, no por localhost. El servicio de la aplicación debe conectarse al servicio llamado "postgres".

## Scripts SQL Utilizados

### docker/init-schema.sql
```sql
-- Crea la base de datos si no existe
-- Crea el esquema con el nombre especificado
-- Asigna el propietario al usuario especificado
```

### docker/init-tables.sql
```sql
-- Establece el search_path al esquema correcto
-- Crea la tabla payment_orders con sus índices
-- Crea la tabla idempotency_records con sus índices
```

## Estructura de Red

Se creó una red bridge personalizada llamada `payment-network` que permite:
- Comunicación entre contenedores por nombre
- Aislamiento de la red del host
- DNS interno automático

## Volúmenes

### postgres-data
- **Tipo:** Local volume
- **Propósito:** Persistir los datos de PostgreSQL
- **Ubicación:** Gestionado por Docker
- **Persistencia:** Los datos sobreviven al reinicio de contenedores

## Comandos de Uso

### Iniciar los servicios
```bash
docker-compose up -d
```

### Ver logs en tiempo real
```bash
docker-compose logs -f
```

### Verificar estado de servicios
```bash
docker-compose ps
```

### Detener servicios
```bash
docker-compose down
```

### Detener y eliminar volúmenes (elimina datos)
```bash
docker-compose down -v
```

### Reconstruir la aplicación después de cambios
```bash
docker-compose up -d --build payment-order-service
```

### Acceder a la base de datos
```bash
docker-compose exec postgres psql -U postgres -d postgres
```

Dentro de psql:
```sql
SET search_path TO paymentorder;
\dt
SELECT * FROM payment_orders;
```

## Flujo de Inicialización

1. **Docker Compose inicia el servicio PostgreSQL**
   - Descarga la imagen postgres:15-alpine si no existe
   - Crea el contenedor con las variables de entorno
   - Monta los volúmenes y scripts

2. **PostgreSQL ejecuta scripts de inicialización**
   - Ejecuta `/docker-entrypoint-initdb.d/init-db.sh`
   - El script procesa los templates SQL
   - Crea el esquema `paymentorder`
   - Crea las tablas `payment_orders` e `idempotency_records`

3. **Healthcheck verifica disponibilidad**
   - Ejecuta `pg_isready -U postgres` cada 10 segundos
   - Máximo 5 reintentos antes de marcar como unhealthy

4. **Docker Compose inicia el servicio de la aplicación**
   - Construye la imagen desde el Dockerfile
   - Espera a que PostgreSQL esté healthy
   - Inicia la aplicación Spring Boot
   - Se conecta a PostgreSQL usando las variables de entorno

## Beneficios de esta Configuración

1. **Reproducibilidad:** Cualquier desarrollador puede levantar el entorno completo con un solo comando
2. **Aislamiento:** Los servicios corren en una red aislada
3. **Persistencia:** Los datos de PostgreSQL se mantienen entre reinicios
4. **Orden de inicialización:** La aplicación espera a que la base de datos esté lista
5. **Configuración centralizada:** Todas las variables en un solo archivo
6. **Scripts automáticos:** La base de datos se inicializa automáticamente con el esquema correcto

## Verificación

Para verificar que todo funciona correctamente:

1. Iniciar los servicios:
   ```bash
   docker-compose up -d
   ```

2. Verificar que ambos contenedores estén running:
   ```bash
   docker-compose ps
   ```

3. Verificar logs de PostgreSQL para confirmar inicialización:
   ```bash
   docker-compose logs postgres
   ```
   
   Deberías ver:
   ```
   Initializing database: postgres with schema: paymentorder
   Creating schema...
   Creating tables...
   Database initialization completed successfully!
   ```

4. Verificar logs de la aplicación:
   ```bash
   docker-compose logs payment-order-service
   ```

5. Probar la conexión a la base de datos:
   ```bash
   docker-compose exec postgres psql -U postgres -d postgres -c "SET search_path TO paymentorder; \dt"
   ```

6. Probar el endpoint de la aplicación:
   ```bash
   curl http://localhost:8080/actuator/health
   ```

## Resolución de Problemas

### La aplicación no puede conectarse a la base de datos

**Causa:** PostgreSQL aún no está listo
**Solución:** El healthcheck debería prevenir esto, pero verifica los logs:
```bash
docker-compose logs postgres
```

### Los scripts SQL no se ejecutaron

**Causa:** Los archivos ya existen de una ejecución anterior
**Solución:** Elimina los volúmenes y reinicia:
```bash
docker-compose down -v
docker-compose up -d
```

### Error de permisos en init-db.sh

**Causa:** El script no tiene permisos de ejecución
**Solución:** Desde WSL o Git Bash:
```bash
chmod +x docker/init-db.sh
```

### La aplicación no inicia

**Causa:** Error en la compilación
**Solución:** Reconstruye la imagen:
```bash
docker-compose up -d --build payment-order-service
```

## Notas Adicionales

- Los scripts de inicialización solo se ejecutan cuando el volumen de datos está vacío
- Para reinicializar la base de datos, debes eliminar el volumen con `-v`
- Las credenciales actuales son para desarrollo, no usar en producción
- Se puede usar un archivo `.env` para externalizar las variables de entorno

## Archivos de Configuración

```
javaProject/
├── docker-compose.yml           # Orquestación de contenedores
├── Dockerfile                   # Imagen de la aplicación Java
├── DOCKER-COMPOSE-README.md     # Documentación de uso
├── SESION_DOCKER_COMPOSE.md    # Este archivo (resumen de la sesión)
└── docker/
    ├── init-db.sh              # Script de procesamiento de templates
    ├── init-schema.sql         # Template para crear esquema
    ├── init-tables.sql         # Template para crear tablas
    └── prepare-init-scripts.bat # Script Windows (opcional)
```

## Conclusión

Se ha configurado exitosamente un entorno Docker Compose completo que:
- Despliega PostgreSQL con configuración específica
- Inicializa automáticamente la base de datos con los scripts proporcionados
- Despliega la aplicación Java conectada a PostgreSQL
- Maneja correctamente el orden de inicialización
- Provee persistencia de datos
- Es fácilmente reproducible en cualquier entorno

La configuración está lista para usarse con el comando:
```bash
docker-compose up -d
```
