# Duck Store API Documentation

This document describes the REST APIs exposed by the Duck Store backend.

**Base URL (local):** `http://localhost:9090`

- Warehouse APIs manage duck inventory and are used by the React UI.
- Store API calculates an order price quote. It is backend-only; it does not create or persist an order.

> **Note:** JSON examples below illustrate the API contract based on the project implementation. Confirm response field names and error payload fields against the running application before treating examples as captured production responses.

---

## 1. Warehouse APIs

Base path: `/api/v1/ducks`

### 1.1 List active ducks

Returns active warehouse records. Logically deleted records are excluded.

**Request**

```http
GET /api/v1/ducks
```

```bash
curl -X GET http://localhost:9090/api/v1/ducks
```

**Example response — `200 OK`**

```json
[
  {
    "id": 3,
    "color": "GREEN",
    "size": "XLARGE",
    "price": 12.00,
    "quantity": 123,
    "deleted": false
  },
  {
    "id": 4,
    "color": "RED",
    "size": "SMALL",
    "price": 22.00,
    "quantity": 232,
    "deleted": false
  }
]
```

### 1.2 Add a duck

Creates a warehouse record. If an active record with the same color, size, and price already exists, its quantity is increased instead of creating a duplicate.

**Request**

```http
POST /api/v1/ducks
Content-Type: application/json
```

```bash
curl -X POST http://localhost:9090/api/v1/ducks \
  -H "Content-Type: application/json" \
  -d '{
    "color": "RED",
    "size": "XLARGE",
    "price": 22.00,
    "quantity": 10
  }'
```

**Example response — `200 OK` or `201 Created`**

```json
{
  "id": 14,
  "color": "RED",
  "size": "XLARGE",
  "price": 22.00,
  "quantity": 76,
  "deleted": false
}
```

The status code depends on the controller implementation. The example quantity assumes the matching record previously had 66 units.

### 1.3 Get a duck by ID

**Request**

```http
GET /api/v1/ducks/{id}
```

```bash
curl -X GET http://localhost:9090/api/v1/ducks/14
```

**Example response — `200 OK`**

```json
{
  "id": 14,
  "color": "RED",
  "size": "XLARGE",
  "price": 22.00,
  "quantity": 66,
  "deleted": false
}
```

### 1.4 Update a duck

Updates the price and quantity of an existing duck. Color and size are not editable through this operation.

**Request**

```http
PUT /api/v1/ducks/{id}
Content-Type: application/json
```

```bash
curl -X PUT http://localhost:9090/api/v1/ducks/14 \
  -H "Content-Type: application/json" \
  -d '{
    "price": 24.50,
    "quantity": 80
  }'
```

**Example response — `200 OK`**

```json
{
  "id": 14,
  "color": "RED",
  "size": "XLARGE",
  "price": 24.50,
  "quantity": 80,
  "deleted": false
}
```

### 1.5 Delete a duck

Performs a logical delete. The record remains in the database, but it is marked deleted and is excluded from active inventory results.

**Request**

```http
DELETE /api/v1/ducks/{id}
```

```bash
curl -X DELETE http://localhost:9090/api/v1/ducks/14
```

**Expected response**

```http
204 No Content
```

There is no response body for a `204 No Content` response.

---

## 2. Store API — Calculate an order price

The Store module exposes one endpoint to calculate a price quote. It does not save an order or deduct inventory quantity.

### 2.1 Calculate order price

**Request**

```http
POST /api/v1/store/orders
Content-Type: application/json
```

```bash
curl -X POST http://localhost:9090/api/v1/store/orders \
  -H "Content-Type: application/json" \
  -d '{
    "color": "RED",
    "size": "XLARGE",
    "quantity": 1200,
    "destinationCountry": "India",
    "shippingMode": "AIR"
  }'
```

The request fields are:

| Field | Type | Description |
|---|---|---|
| `color` | Enum | `RED`, `GREEN`, `YELLOW`, `BLACK` |
| `size` | Enum | `XLARGE`, `LARGE`, `MEDIUM`, `SMALL`, `XSMALL` |
| `quantity` | Integer | Requested quantity; must be positive |
| `destinationCountry` | String | Destination country |
| `shippingMode` | Enum | `LAND`, `AIR`, `SEA` |

The client does not provide a unit price. The backend retrieves the lowest-priced active warehouse record matching the requested color and size.

**Example response — `200 OK`**

Assuming the lowest active RED/XLARGE warehouse price is USD 22.00:

```json
{
  "packageType": "WOOD",
  "protectionTypes": [
    "POLYSTYRENE_BALLS"
  ],
  "pricingResult": {
    "unitPrice": 22.00,
    "baseCost": 26400.00,
    "breakdown": [
      {
        "description": "Quantity discount (20%)",
        "amount": -5280.00
      },
      {
        "description": "Packaging adjustment (WOOD)",
        "amount": 1320.00
      },
      {
        "description": "Country surcharge (India)",
        "amount": 5016.00
      },
      {
        "description": "Shipping charge (AIR)",
        "amount": 30600.00
      }
    ],
    "total": 58056.00
  }
}
```

The example shows the pricing breakdown:

- Base cost: `22.00 × 1200 = 26400.00`
- Quantity discount: `20%` of base cost
- Wood packaging charge: `5%` of base cost
- India surcharge: `19%` of base cost
- Air shipping: `30.00 × 1200`, reduced by `15%` because quantity exceeds 1,000

Percentage adjustments are calculated independently against the base cost, not compounded against the running total.

---

## 3. Business Rules

### 3.1 Packaging

| Duck size | Package type |
|---|---|
| `XLARGE`, `LARGE` | `WOOD` |
| `MEDIUM` | `CARDBOARD` |
| `SMALL`, `XSMALL` | `PLASTIC` |

### 3.2 Shipping protection

| Shipping mode | Package type | Protection material |
|---|---|---|
| `LAND` | Any | `POLYSTYRENE_BALLS` |
| `AIR` | `WOOD` or `CARDBOARD` | `POLYSTYRENE_BALLS` |
| `AIR` | `PLASTIC` | `BUBBLE_WRAP_BAGS` |
| `SEA` | Any | `MOISTURE_ABSORBING_BEADS`, `BUBBLE_WRAP_BAGS` |

### 3.3 Pricing

| Rule | Adjustment |
|---|---:|
| Quantity greater than 100 | 20% discount |
| Wood packaging | +5% of base cost |
| Plastic packaging | +10% of base cost |
| Cardboard packaging | -1% of base cost |
| USA | +18% of base cost |
| Bolivia | +13% of base cost |
| India | +19% of base cost |
| Other countries | +15% of base cost |
| Sea shipping | USD 400 flat |
| Land shipping | USD 10 per unit |
| Air shipping | USD 30 per unit |
| Air quantity greater than 1,000 | 15% reduction on air shipping charge |

All percentage adjustments use the base cost as their calculation basis. Monetary calculations use `BigDecimal` and are rounded to two decimal places.

---

## 4. Error Handling

The backend validates request payloads and uses centralized exception handling.

Common HTTP status codes:

| HTTP status | Meaning | Example |
|---|---|---|
| `400 Bad Request` | Invalid request or validation failure | Missing required field, invalid enum, non-positive quantity |
| `404 Not Found` | Requested resource or matching active duck not found | Unknown duck ID or no active duck for requested color and size |
| `409 Conflict` | Request conflicts with current application state, where applicable | Business conflict |
| `500 Internal Server Error` | Unexpected server-side failure | Unhandled application error |

**Example invalid Store request**

```bash
curl -X POST http://localhost:9090/api/v1/store/orders \
  -H "Content-Type: application/json" \
  -d '{
    "color": "PURPLE",
    "size": "XLARGE",
    "quantity": 0,
    "destinationCountry": "India",
    "shippingMode": "AIR"
  }'
```

This request should fail validation because `PURPLE` is not a supported color and quantity must be positive.

**Example missing warehouse stock**

A valid Store request for a color/size combination with no active warehouse record returns `404 Not Found`.

> The exact error response JSON depends on the fields in the project's `ErrorResponse` class. Use the actual response from the running backend when documenting the final payload.

---

## 5. Quick API Checklist

| Module | Method | Endpoint | Purpose |
|---|---|---|---|
| Warehouse | GET | `/api/v1/ducks` | List active ducks |
| Warehouse | POST | `/api/v1/ducks` | Add or merge duck quantity |
| Warehouse | GET | `/api/v1/ducks/{id}` | Get duck by ID |
| Warehouse | PUT | `/api/v1/ducks/{id}` | Update price and quantity |
| Warehouse | DELETE | `/api/v1/ducks/{id}` | Logically delete duck |
| Store | POST | `/api/v1/store/orders` | Calculate order price quote |
