#!/bin/bash
set -e

# Variables de entorno
DB_NAME="${POSTGRES_DB:-postgres}"
DB_USER="${POSTGRES_USER:-postgres}"
DB_SCHEMA="${DB_SCHEMA:-paymentorder}"

echo "Initializing database: $DB_NAME with schema: $DB_SCHEMA"

# Reemplazar placeholders en init-schema.sql
sed -e "s/__DB_NAME__/${DB_NAME}/g" \
    -e "s/__SCHEMA_NAME__/${DB_SCHEMA}/g" \
    -e "s/__OWNER__/${DB_USER}/g" \
    /docker-entrypoint-initdb.d/01-init-schema.sql.template > /tmp/01-init-schema.sql

# Reemplazar placeholders en init-tables.sql
sed -e "s/__SCHEMA_NAME__/${DB_SCHEMA}/g" \
    /docker-entrypoint-initdb.d/02-init-tables.sql.template > /tmp/02-init-tables.sql

# Ejecutar los scripts SQL procesados
echo "Creating schema..."
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" -f /tmp/01-init-schema.sql

echo "Creating tables..."
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" -f /tmp/02-init-tables.sql

echo "Database initialization completed successfully!"
