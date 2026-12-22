# Duck Store

A full-stack duck inventory and pricing application built with **Spring Boot**, **MySQL**, and **React (Vite)**.

The project contains two backend areas:

- **Warehouse module** – manages duck inventory.
- **Store module** – calculates an order quote using warehouse prices, packaging rules, destination-country surcharges, and shipping costs.

The Store module is backend-only. The React UI is for Warehouse inventory management.

---

## 1. Technology Stack

### Backend
- Java 21 language level
- Spring Boot 4.2.1
- Spring Data JPA / Hibernate
- MySQL 8
- Flyway database migrations
- Bean Validation
- Maven

### Frontend
- React
- Vite
- JavaScript
- CSS

---

## 2. Project Structure

```text
duck-store/
├── backend/
│   ├── src/main/java/com/sanz/duck_app/
│   │   ├── config/             # Configuration properties
│   │   ├── constant/           # Constants and enums
│   │   ├── controller/         # REST controllers
│   │   ├── dto/                # Request and response DTOs
│   │   ├── entity/             # JPA entities
│   │   ├── exception/          # Exceptions and global handler
│   │   ├── repository/         # Spring Data repositories
│   │   ├── service/            # Business services
│   │   └── strategy/           # Shipping cost strategies
│   └── src/main/resources/
│       ├── db/migration/       # Flyway SQL migrations
│       └── application.properties
└── frontend/
    ├── src/
    │   ├── services/           # Backend API calls
    │   ├── App.jsx
    │   └── App.css
    └── package.json
```

---

## 3. Prerequisites

Install the following before running the project:

- JDK compatible with the configured Java release (Java 21 or later)
- Maven 3.9+
- MySQL 8
- Node.js and npm
- Git

Check installations:

```bash
java -version
mvn -version
mysql --version
node --version
npm --version
```

---

## 4. Database Setup

Start the MySQL server and create the application databases:

```sql
CREATE DATABASE duck_app;
CREATE DATABASE duck_app_test;
```

Configure the database credentials through environment variables. Do not commit database passwords to Git.

For example, in the terminal session used to start the backend:

```bash
export DB_PASSWORD='your_mysql_password'
```

The backend configuration should use the `DB_PASSWORD` environment variable for the MySQL password. Check `backend/src/main/resources/application.properties` for the configured database username, URL, and port.

Flyway runs the SQL migrations from:

```text
backend/src/main/resources/db/migration/
```

The application schema is created/updated by Flyway on startup.

---

## 5. Run the Backend

Open a terminal:

```bash
cd backend
```

Set the database password if it is not already set in the current terminal:

```bash
export DB_PASSWORD='your_mysql_password'
```

Run the Spring Boot application:

```bash
mvn spring-boot:run
```

The backend runs at:

```text
http://localhost:9090
```

To build and run tests:

```bash
mvn clean test
```

To package the application:

```bash
mvn clean package
```

---

## 6. Run the Frontend

Open another terminal from the project root:

```bash
cd frontend
npm install
npm run dev
```

Vite starts the frontend at:

```text
http://localhost:5173
```

Open that URL in a browser. The frontend calls the backend at:

```text
http://localhost:9090/api/v1/ducks
```

Make sure the backend is running before using the UI.

---

## 7. Warehouse Module

The Warehouse module provides CRUD operations for duck inventory.

### Duck fields

| Field | Description |
|---|---|
| `id` | Unique inventory record ID |
| `color` | `RED`, `GREEN`, `YELLOW`, `BLACK` |
| `size` | `XLARGE`, `LARGE`, `MEDIUM`, `SMALL`, `XSMALL` |
| `price` | Unit price in USD |
| `quantity` | Available quantity |
| `deleted` | Logical-delete flag |

### API endpoints

Base path: `/api/v1/ducks`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/ducks` | List active ducks |
| POST | `/api/v1/ducks` | Add a duck or merge its quantity with an existing matching record |
| GET | `/api/v1/ducks/{id}` | Get a duck by ID |
| PUT | `/api/v1/ducks/{id}` | Update price and quantity |
| DELETE | `/api/v1/ducks/{id}` | Logically delete a duck |

Adding a duck with the same color, size, and price merges the incoming quantity into the existing record. The database unique constraint and atomic upsert protect this operation against concurrent inserts.

Deleted records are excluded from the active inventory list.

---

## 8. Store Module

The Store module exposes a backend endpoint that calculates a price quote. It does not provide a Store UI.

### Order pricing endpoint

```http
POST /api/v1/store/orders
Content-Type: application/json
```

Example request:

```json
{
  "color": "RED",
  "size": "LARGE",
  "quantity": 120,
  "destinationCountry": "India",
  "shippingMode": "AIR"
}
```

The request does not contain a unit price. The backend looks up active warehouse records for the requested color and size and selects the lowest unit price.

### Packaging rules

| Duck size | Package type |
|---|---|
| XLARGE, LARGE | WOOD |
| MEDIUM | CARDBOARD |
| SMALL, XSMALL | PLASTIC |

### Protection rules

| Shipping mode | Package type | Protection |
|---|---|---|
| LAND | Any | POLYSTYRENE_BALLS |
| AIR | WOOD or CARDBOARD | POLYSTYRENE_BALLS |
| AIR | PLASTIC | BUBBLE_WRAP_BAGS |
| SEA | Any | MOISTURE_ABSORBING_BEADS and BUBBLE_WRAP_BAGS |

### Pricing rules

- Base cost = unit price × quantity.
- Quantity greater than 100: 20% discount.
- WOOD packaging: add 5% of base cost.
- PLASTIC packaging: add 10% of base cost.
- CARDBOARD packaging: subtract 1% of base cost.
- Country surcharge:
  - USA: 18%
  - Bolivia: 13%
  - India: 19%
  - Other countries: 15%
- SEA shipping: flat USD 400.
- LAND shipping: USD 10 per unit.
- AIR shipping: USD 30 per unit.
- AIR shipping quantity greater than 1,000: reduce the air shipping charge by 15%.

Percentage adjustments are calculated independently against the base cost, rather than compounded on the running total. Monetary calculations use `BigDecimal` and round to two decimal places.

The response contains the package type, protection types, unit/base pricing information, itemized adjustments, and final total.

---

## 9. Shipping Configuration

Shipping values are externalized in Spring configuration rather than embedded in the shipping strategy implementations.

The configured properties are:

```properties
store.shipping.land-cost-per-unit=10.00
store.shipping.air-cost-per-unit=30.00
store.shipping.sea-flat-cost=400.00
store.shipping.air-discount-multiplier=0.85
store.shipping.air-discount-threshold=1000
```

Update these properties in the backend configuration to change the shipping amounts or threshold.

---

## 10. Tests

Run the backend test suite:

```bash
cd backend
mvn clean test
```

The test suite includes coverage for:

- Warehouse service behavior.
- Warehouse database integration and concurrent add/merge behavior.
- Logical deletion.
- Packaging rules.
- Pricing calculations.
- Land, Air, and Sea shipping strategies.
- Shipping strategy resolution.
- Store service behavior.

The integration tests use the configured test database (`duck_app_test`). Ensure MySQL is running and the test database exists before running them.

---

## 11. Suggested Local Run Order

1. Start MySQL.
2. Create `duck_app` and `duck_app_test`.
3. Export `DB_PASSWORD`.
4. Start the backend from `backend/` using `mvn spring-boot:run`.
5. Start the frontend from `frontend/` using `npm install` (first run only) and `npm run dev`.
6. Open `http://localhost:5173`.

---

## 12. Notes

- Do not commit secrets, database passwords, or local environment files.
- The backend must be running for the frontend to load and modify warehouse inventory.
- The Store order-pricing API can be tested independently using an API client such as Postman or `curl`.
- The Store endpoint calculates a quote; it does not create a persisted order or reduce warehouse quantity.
