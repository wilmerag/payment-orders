# Generación de OpenAPI 3.0 desde WSDL

## Objetivo
Convertir la especificación SOAP (WSDL) del servicio `PaymentOrderService` a una especificación REST con OpenAPI 3.0.

## Descripción del Proyecto
Se realizó la migración de un servicio SOAP legacy a una API REST moderna, definiendo tres endpoints principales para la gestión de órdenes de pago.

## Archivos Utilizados como Referencia
- **PaymentOrderService.wsdl** - Especificación SOAP del servicio legacy
- **SubmitPaymentOrderRequest.xml** - Ejemplo de solicitud para crear orden de pago
- **SubmitPaymentOrderResponse.xml** - Ejemplo de respuesta al crear orden de pago
- **GetPaymentOrderStatusRequest.xml** - Ejemplo de solicitud para obtener estado
- **GetPaymentOrderStatusResponse.xml** - Ejemplo de respuesta con estado de la orden

## Endpoints Implementados

### 1. POST /payment-initiation/payment-orders
**Descripción:** Inicia una nueva orden de pago.

**Request:**
```json
{
  "externalId": "EXT-123",
  "debtorIban": "EC12DEBTOR",
  "creditorIban": "EC98CREDITOR",
  "amount": 150.75,
  "currency": "USD",
  "remittanceInfo": "Factura 001-123",
  "requestedExecutionDate": "2025-10-31"
}
```

**Response (201 Created):**
```json
{
  "paymentOrderId": "PO-0001",
  "status": "SETTLED"
}
```

---

### 2. GET /payment-initiation/payment-orders/{id}
**Descripción:** Recupera los detalles de una orden de pago existente.

**Parameters:**
- `id` (path, required) - Identificador de la orden de pago

**Response (200 OK):**
```json
{
  "paymentOrderId": "PO-0001",
  "status": "SETTLED"
}
```

**Respuestas:**
- `200 OK` - Orden de pago encontrada
- `404 Not Found` - Orden de pago no encontrada

---

### 3. GET /payment-initiation/payment-orders/{id}/status
**Descripción:** Obtiene el estado actual de una orden de pago.

**Parameters:**
- `id` (path, required) - Identificador de la orden de pago

**Response (200 OK):**
```json
{
  "paymentOrderId": "PO-0001",
  "status": "SETTLED",
  "lastUpdate": "2025-10-30T16:25:30Z"
}
```

**Respuestas:**
- `200 OK` - Estado obtenido exitosamente
- `404 Not Found` - Orden de pago no encontrada

---

## Esquemas Definidos

### SubmitPaymentOrderRequest
| Campo | Tipo | Requerido | Descripción |
|-------|------|----------|-------------|
| externalId | string | Sí | ID externo de la orden |
| debtorIban | string | Sí | IBAN del deudor |
| creditorIban | string | Sí | IBAN del acreedor |
| amount | decimal | Sí | Monto de la transferencia |
| currency | string | Sí | Código de moneda (ej: USD) |
| remittanceInfo | string | No | Información de remesa/concepto |
| requestedExecutionDate | date | Sí | Fecha solicitada de ejecución |

### SubmitPaymentOrderResponse
| Campo | Tipo | Requerido |
|-------|------|----------|
| paymentOrderId | string | Sí |
| status | string | Sí |

### GetPaymentOrderStatusResponse
| Campo | Tipo | Requerido |
|-------|------|----------|
| paymentOrderId | string | Sí |
| status | string | Sí |
| lastUpdate | date-time | Sí |

---

## Especificación OpenAPI

**Archivo Generado:** `openapi.yaml`

**Características:**
- ✅ Versión OpenAPI 3.0.3
- ✅ Soporta JSON y XML
- ✅ Esquemas completos con ejemplos
- ✅ Códigos de estado HTTP definidos
- ✅ Namespaces XML según especificación WSDL original

