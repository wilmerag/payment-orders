#!/bin/bash

# Script: init-postgres.sh
# Usage: init-postgres.sh <db_name> <username> <password> <schema_name> [container_name] [image_name]

set -e

usage() {
    echo "Usage: $0 <db_name> <username> <password> <schema_name> [container_name] [image_name]"
    echo "Example: $0 payment_orders_db admin mypassword miEsquema"
    exit 1
}

validate_identifier() {
    local value="$1"
    local label="$2"
    
    if ! [[ "$value" =~ ^[A-Za-z0-9_]+$ ]]; then
        echo "Error: $label contains invalid characters. Use only letters, numbers, and underscore."
        exit 1
    fi
}

# Check required parameters
if [ -z "$1" ] || [ -z "$2" ] || [ -z "$3" ] || [ -z "$4" ]; then
    usage
fi

DB_NAME="$1"
PG_USER="$2"
PG_PASSWORD="$3"
SCHEMA_NAME="$4"
CONTAINER_NAME="${5:-postgres-payment-orders}"
IMAGE_NAME="${6:-postgres:latest}"

# Validate identifier-like parameters (letters, numbers, underscore only)
validate_identifier "$DB_NAME" "Database name"
validate_identifier "$PG_USER" "Username"
validate_identifier "$SCHEMA_NAME" "Schema name"

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
SCHEMA_PATH="$SCRIPT_DIR/init-schema.sql"
TABLES_PATH="$SCRIPT_DIR/init-tables.sql"

echo "=========================================="
echo "PostgreSQL Docker Setup"
echo "=========================================="
echo "Database Name: $DB_NAME"
echo "Username: $PG_USER"
echo "Schema Name: $SCHEMA_NAME"
echo "Container Name: $CONTAINER_NAME"
echo "Image: $IMAGE_NAME"
echo "=========================================="

echo ""
echo "[1/5] Preparing init scripts..."
TMP_DIR=$(mktemp -d -t pg-init-XXXXXXXXXX)
GEN_SCHEMA_PATH="$TMP_DIR/init-schema.sql"
GEN_TABLES_PATH="$TMP_DIR/init-tables.sql"

# Replace placeholders in schema file
if ! sed -e "s/__DB_NAME__/$DB_NAME/g" \
        -e "s/__SCHEMA_NAME__/$SCHEMA_NAME/g" \
        -e "s/__OWNER__/$PG_USER/g" \
        "$SCHEMA_PATH" > "$GEN_SCHEMA_PATH" 2>/dev/null; then
    echo "Error: Failed to prepare init-schema.sql"
    exit 1
fi

# Replace placeholders in tables file
if ! sed "s/__SCHEMA_NAME__/$SCHEMA_NAME/g" "$TABLES_PATH" > "$GEN_TABLES_PATH" 2>/dev/null; then
    echo "Error: Failed to prepare init-tables.sql"
    exit 1
fi

echo ""
echo "[2/5] Downloading PostgreSQL image from Docker Hub..."
echo "Image: $IMAGE_NAME"
if ! docker pull "$IMAGE_NAME"; then
    echo "Error: Failed to download PostgreSQL Docker image"
    echo "Please check your internet connection and try again"
    exit 1
fi
echo "✓ PostgreSQL image downloaded successfully"

echo ""
echo "[3/5] Cleaning up existing container..."
docker stop "$CONTAINER_NAME" >/dev/null 2>&1 || true
docker rm "$CONTAINER_NAME" >/dev/null 2>&1 || true

echo ""
echo "[4/5] Starting PostgreSQL container..."
CONTAINER_ID=$(docker run -d --name "$CONTAINER_NAME" \
        -e POSTGRES_DB="$DB_NAME" \
        -e POSTGRES_USER="$PG_USER" \
        -e POSTGRES_PASSWORD="$PG_PASSWORD" \
        -p 5432:5432 \
        -v "$GEN_SCHEMA_PATH:/docker-entrypoint-initdb.d/01-init-schema.sql" \
        -v "$GEN_TABLES_PATH:/docker-entrypoint-initdb.d/02-init-tables.sql" \
        "$IMAGE_NAME" 2>&1)

if [ -z "$CONTAINER_ID" ] || [[ "$CONTAINER_ID" == *"Error"* ]]; then
    echo "Error: Failed to start Docker container"
    echo "Message: $CONTAINER_ID"
    echo ""
    echo "Common causes:"
    echo "  1. Port 5432 is already in use: docker ps | grep 5432"
    echo "  2. Container name already exists: docker rm $CONTAINER_NAME"
    exit 1
fi

echo ""
echo "[5/5] Waiting for PostgreSQL to be ready..."
RETRIES=0
MAX_RETRIES=30

while [ $RETRIES -lt $MAX_RETRIES ]; do
    if docker exec "$CONTAINER_NAME" pg_isready -U "$PG_USER" >/dev/null 2>&1; then
        echo "PostgreSQL is ready!"
        break
    fi
    
    echo "  Waiting... (attempt $RETRIES/$MAX_RETRIES)"
    RETRIES=$((RETRIES + 1))
    sleep 2
done

if [ $RETRIES -eq $MAX_RETRIES ]; then
    echo "Error: PostgreSQL failed to start within timeout"
    docker logs "$CONTAINER_NAME"
    exit 1
fi

echo ""
echo "Initialization scripts executed during container setup."

echo ""
echo "=========================================="
echo "PostgreSQL setup completed successfully!"
echo "=========================================="
echo ""
echo "Connection details:"
echo "  Host: localhost"
echo "  Port: 5432"
echo "  Database: $DB_NAME"
echo "  Username: $PG_USER"
echo "  Password: (as provided)"
echo "  Schema: $SCHEMA_NAME"
echo ""
echo "To access the container:"
echo "  docker exec -it $CONTAINER_NAME psql -U $PG_USER -d $DB_NAME"
echo ""
echo "To stop the container:"
echo "  docker stop $CONTAINER_NAME"
echo ""
echo "To remove the container:"
echo "  docker rm $CONTAINER_NAME"
echo "=========================================="

exit 0
