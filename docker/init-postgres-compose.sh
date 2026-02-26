#!/bin/bash
set -e

DB_NAME="${POSTGRES_DB:-postgres}"
PG_USER="${POSTGRES_USER:-postgres}"
SCHEMA_NAME="${DB_SCHEMA:-paymentorder}"

TEMPLATE_SCHEMA="/docker-scripts/init-schema.sql"
TEMPLATE_TABLES="/docker-scripts/init-tables.sql"

TMP_DIR="/tmp/pg-init"
mkdir -p "$TMP_DIR"

GEN_SCHEMA_PATH="$TMP_DIR/init-schema.sql"
GEN_TABLES_PATH="$TMP_DIR/init-tables.sql"

# Replace placeholders in schema file
sed -e "s/__DB_NAME__/$DB_NAME/g" \
    -e "s/__SCHEMA_NAME__/$SCHEMA_NAME/g" \
    -e "s/__OWNER__/$PG_USER/g" \
    "$TEMPLATE_SCHEMA" | grep -v "CREATE DATABASE" | grep -v "pg_database" | grep -v "DO \$\$" | grep -v "BEGIN" | grep -v "IF NOT EXISTS" | grep -v "EXECUTE format" | grep -v "END IF" | grep -v "END \$\$" > "$GEN_SCHEMA_PATH"

# Add schema creation command
echo "CREATE SCHEMA IF NOT EXISTS \"$SCHEMA_NAME\" AUTHORIZATION \"$PG_USER\";" > "$GEN_SCHEMA_PATH"

# Replace placeholders in tables file
sed -e "s/__SCHEMA_NAME__/$SCHEMA_NAME/g" \
    "$TEMPLATE_TABLES" > "$GEN_TABLES_PATH"

# Execute generated scripts
psql -v ON_ERROR_STOP=1 --username "$PG_USER" --dbname "$DB_NAME" -f "$GEN_SCHEMA_PATH"
psql -v ON_ERROR_STOP=1 --username "$PG_USER" --dbname "$DB_NAME" -f "$GEN_TABLES_PATH"
