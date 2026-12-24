
# ShopSphere – Full-Stack E-Commerce Microservices Platform

ShopSphere is a full-stack e-commerce application developed using **Java 21, Spring Boot, React, JavaScript, PostgreSQL and Microservices Architecture**.

The application is designed to demonstrate real-world software engineering concepts, including customer authentication, product management, inventory management, shopping cart operations, order management and payment gateway integration.

## 1. Features

### Authentication and Security
- Customer registration and login.
- JWT-based authentication.
- BCrypt password hashing.
- Access-token generation and validation.
- Refresh-token rotation.
- Refresh-token reuse detection.
- Token-family revocation.
- Customer profile and password management.
- Logout functionality.

### Product and Inventory Management
- Create, retrieve, update and delete products.
- Search products by name and category.
- Pagination and sorting.
- Product stock management.
- Product status management.
- Product reviews and ratings.

### Shopping Cart and Orders
- Browse products.
- Add products to the shopping cart.
- Update quantities and remove products.
- Place customer orders.
- Retrieve customer order history.
- View individual order details.
- Cancel orders.
- Communicate with Product Service for product and stock information.

### Payment Processing
- Create payment records.
- Razorpay payment gateway integration.
- Retrieve payment information.
- Retrieve checkout details.
- Verify payment signatures.
- Track payment status.

**Payment status:** Backend payment APIs and Razorpay-related functionality are implemented. Customer-facing checkout integration is still in progress. Creating a gateway order or payment attempt does not itself confirm that money has been captured.

---

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend development |
| Spring Boot | Backend framework |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| PostgreSQL | Relational database |
| JWT | Token-based authentication |
| BCrypt | Password hashing |
| SHA-256 | Refresh-token hashing |
| React | Frontend development |
| JavaScript | Frontend programming |
| React Router | Frontend navigation |
| Vite | Frontend build and development |
| Maven | Java build management |
| Docker | Containerization |
| Docker Compose | Local database setup |
| Razorpay | Payment gateway |
| Postman | API testing |
| Git and GitHub | Version control |

---

## 3. System Architecture

ShopSphere uses microservices architecture. Each service handles a separate business responsibility.

```mermaid
flowchart TB
    CUSTOMER["Customer"]
    FRONTEND["React Frontend<br/>Port 5173"]
    GATEWAY["API Gateway<br/>Port 8082"]

    AUTH["Auth Service<br/>Port 8081"]
    PRODUCT["Product Service<br/>Port 8083"]
    ORDER["Order Service<br/>Port 8084"]
    PAYMENT["Payment Service<br/>Port 8085"]

    AUTHDB[("Auth Database")]
    PRODUCTDB[("Product Database")]
    ORDERDB[("Order Database")]
    PAYMENTDB[("Payment Database")]

    RAZORPAY["Razorpay Gateway"]

    CUSTOMER --> FRONTEND
    FRONTEND --> GATEWAY

    GATEWAY --> AUTH
    GATEWAY --> PRODUCT
    GATEWAY --> ORDER

    FRONTEND -. "Direct product API call" .-> PRODUCT
    FRONTEND -. "Checkout integration in progress" .-> PAYMENT

    AUTH --> AUTHDB
    PRODUCT --> PRODUCTDB
    ORDER --> ORDERDB
    PAYMENT --> PAYMENTDB

    ORDER --> PRODUCT
    PAYMENT --> ORDER
    PAYMENT --> RAZORPAY
```

### Service Communication

- React communicates with backend REST APIs.
- API Gateway routes configured authentication, product and order requests.
- Order Service communicates with Product Service.
- Payment Service communicates with Order Service.
- Payment Service integrates with Razorpay.

**Current gateway configuration:** Auth, Product and Order routes are configured. Payment Service currently exposes its REST APIs directly on port `8085`; its Gateway route is a planned improvement.

---

## 4. Microservices Overview

### Authentication Service

**Port:** `8081`

Responsible for customer identity and authentication.

Main endpoints:

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/auth/register` | Register customer |
| POST | `/auth/login` | Login |
| GET | `/auth/profile` | Retrieve profile greeting |
| GET | `/auth/me` | Retrieve current customer |
| POST | `/auth/refresh` | Refresh tokens |
| POST | `/auth/logout` | Logout |
| PUT | `/auth/change-password` | Change password |

### API Gateway

**Port:** `8082`

Provides a common entry point for configured backend routes.

| Gateway route | Backend |
|---|---|
| `/api/auth/**` | Auth Service |
| `/api/products/**` | Product Service |
| `/api/orders/**` | Order Service |

Responsibilities include request routing and frontend CORS configuration.

### Product Service

**Port:** `8083`

Responsible for product and inventory management.

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/products` | Retrieve products |
| GET | `/products/{id}` | Retrieve product |
| POST | `/products` | Create product |
| PUT | `/products/{id}` | Update product |
| DELETE | `/products/{id}` | Delete product |
| GET | `/products/search` | Search products |
| GET | `/products/{id}/stock` | Retrieve stock |
| PATCH | `/products/{id}/stock/add` | Add stock |
| PATCH | `/products/{id}/stock/reduce` | Reduce stock |
| PATCH | `/products/{id}/status` | Update status |

### Order Service

**Port:** `8084`

Responsible for customer orders.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/orders` | Create order |
| GET | `/orders/{orderId}` | Retrieve order |
| GET | `/orders/customer/{customerId}` | Customer order history |
| PATCH | `/orders/{orderId}/cancel` | Cancel order |

### Payment Service

**Port:** `8085`

Responsible for payment records and Razorpay integration.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/payments` | Create payment |
| GET | `/payments/{paymentId}` | Retrieve payment |
| GET | `/payments/customer/{customerId}` | Customer payments |
| GET | `/payments/{paymentId}/checkout` | Retrieve checkout details |
| POST | `/payments/verify` | Verify payment |

---

## 5. React Frontend

The frontend is built using React and JavaScript with Vite.

**Development URL:** `http://localhost:5173`

Implemented functionality:
- Home page and product listing.
- Customer registration and login.
- Authentication Context.
- Protected routes.
- Customer profile.
- Shopping cart.
- Cart quantity management.
- Order placement.
- Customer order history.
- Individual order details.

### Frontend Routes

| Route | Page | Access |
|---|---|---|
| `/` | Home | Public |
| `/products` | Products | Public |
| `/login` | Login | Public |
| `/register` | Registration | Public |
| `/cart` | Shopping Cart | Protected |
| `/profile` | Profile | Protected |
| `/orders` | Order History | Protected |
| `/orders/:orderId` | Order Details | Protected |

### Frontend Structure

```text
shopsphere-frontend/
|
+-- src/
|   +-- assets/
|   +-- components/
|   |   +-- Cart.jsx
|   |   +-- ProductCard.jsx
|   |   +-- ProtectedRoute.jsx
|   |   +-- ShopHeader.jsx
|   |
|   +-- context/
|   |   +-- AuthContext.jsx
|   |
|   +-- pages/
|   |   +-- HomePage.jsx
|   |   +-- ProductsPage.jsx
|   |   +-- LoginPage.jsx
|   |   +-- RegisterPage.jsx
|   |   +-- ProfilePage.jsx
|   |   +-- OrdersPage.jsx
|   |   +-- OrderDetailsPage.jsx
|   |   +-- NotFoundPage.jsx
|   |
|   +-- services/
|   |   +-- authService.js
|   |   +-- orderService.js
|   |
|   +-- App.jsx
|   +-- main.jsx
|
+-- package.json
+-- package-lock.json
+-- vite.config.js
```

---

## 6. Database Design

ShopSphere uses PostgreSQL, with separate databases configured for its backend services.

| Service | Database |
|---|---|
| Auth Service | `shopsphere_auth_db` |
| Product Service | `shopsphere_product_db` |
| Order Service | `shopsphere_order_db` |
| Payment Service | `shopsphere_payment_db` |

Docker Compose uses PostgreSQL 17.

**Current database setup:** The Compose configuration initializes the Auth database. The other three databases may need to be created separately until automated database initialization is added.

The Compose file maps PostgreSQL host port `5435` to container port `5432`. The Auth Service currently uses `localhost:5432`, while Product, Order and Payment use `localhost:5435`. These settings must be aligned before running the services together.

---

## 7. Repository Structure

```text
ShopSphere/
|
+-- src/
|   +-- main/
|   |   +-- java/com/shopsphere/auth/
|   |   +-- resources/
|   +-- test/
|
+-- shopsphere-api-gateway/
|
+-- shopsphere-product-service/
|
+-- shopsphere-order-service/
|
+-- shopsphere-payment-service/
|
+-- shopsphere-frontend/
|
+-- docker-compose-main-db.yml
+-- ShopSphere-Auth-Service.postman_collection.json
+-- pom.xml
+-- mvnw
+-- mvnw.cmd
+-- README.md
+-- .gitignore
```

The root Java project contains the Authentication Service. The additional services and frontend are maintained in their own directories.

---

## 8. Getting Started

### Prerequisites

- Java Development Kit 21.
- Apache Maven or Maven Wrapper.
- Node.js and npm.
- Docker Desktop.
- PostgreSQL client tools.
- IntelliJ IDEA or another Java IDE.
- Postman.

### Step 1: Clone the repository

```bash
git clone https://github.com/chauhansuraj05/ShopSphere.git
cd ShopSphere
```

### Step 2: Configure environment variables

The backend services use environment variables for sensitive settings.

| Variable | Purpose |
|---|---|
| `DB_USERNAME` | PostgreSQL username |
| `DB_PASSWORD` | PostgreSQL password |
| `JWT_SECRET` | JWT signing secret |
| `RAZORPAY_KEY_ID` | Razorpay Key ID |
| `RAZORPAY_KEY_SECRET` | Razorpay Key Secret |
| `RAZORPAY_BASE_URL` | Razorpay API base URL |

Configure these values locally or using IntelliJ Run Configurations.

Never commit real credentials, passwords, JWT secrets or tokens to GitHub.

The local `.env.docker` and `.env.test` files are excluded from version control.

### Step 3: Start PostgreSQL

From the ShopSphere root:

```powershell
docker compose --env-file .env.docker -f docker-compose-main-db.yml up -d
```

Check the container:

```powershell
docker ps
```

Create the additional service databases if needed:

```sql
CREATE DATABASE shopsphere_product_db;
CREATE DATABASE shopsphere_order_db;
CREATE DATABASE shopsphere_payment_db;
```

Ensure each application's database URL uses the correct PostgreSQL host port.

### Step 4: Configure IntelliJ

For each Spring Boot service:

1. Open Run → Edit Configurations.
2. Select the relevant application.
3. Configure its required environment variables.
4. Save and run.

The Payment Service requires valid Razorpay test-mode credentials for actual gateway interaction.

### Step 5: Start Authentication Service

From the root project directory:

```powershell
mvn spring-boot:run
```

URL: `http://localhost:8081`

### Step 6: Start API Gateway

```powershell
cd shopsphere-api-gateway
mvn spring-boot:run
```

URL: `http://localhost:8082`

### Step 7: Start Product Service

```powershell
cd shopsphere-product-service
mvn spring-boot:run
```

URL: `http://localhost:8083`

### Step 8: Start Order Service

```powershell
cd shopsphere-order-service
mvn spring-boot:run
```

URL: `http://localhost:8084`

### Step 9: Start Payment Service

```powershell
cd shopsphere-payment-service
mvn spring-boot:run
```

URL: `http://localhost:8085`

Configure the required environment variables in each process.

### Step 10: Start React Frontend

In a separate terminal:

```powershell
cd shopsphere-frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

---

## 9. Testing

### Backend

Run from each backend service directory:

```powershell
mvn clean test
```

Configure the required database and environment variables before executing tests.

### Frontend

```powershell
cd shopsphere-frontend

npm install
npm run build
npm run lint
```

### API Testing

The repository currently includes a Postman collection for the Authentication Service. Collections for the other services can be added as the API testing suite expands.

---

## 10. Security Practices

Implemented security features include:

- BCrypt password hashing.
- JWT-based authentication.
- Stateless Spring Security configuration.
- Refresh-token rotation.
- SHA-256 hashing of stored refresh tokens.
- Refresh-token reuse detection.
- Token-family revocation.
- Environment-based configuration for database credentials and signing keys.

Never commit API keys, passwords, tokens or other secrets.

---

## 11. Development Status

| Component | Status |
|---|---|
| Authentication Service | Implemented |
| API Gateway | Auth, Product and Order routes configured |
| Product Service | Implemented |
| Order Service | Implemented |
| Payment Service | Backend implementation present |
| React Frontend | Core shopping and order functionality implemented |
| Customer-facing Razorpay checkout | In progress |
| Payment Gateway route | Planned |
| Complete Docker setup | Planned improvement |
| Centralized API documentation | Planned |
| Automated integration testing | Ongoing |

---

## 12. Future Enhancements

- Complete frontend Razorpay checkout integration.
- Add Payment Service routing through the API Gateway.
- Automate creation of all service databases.
- Add a complete Docker Compose setup for all services.
- Add OpenAPI/Swagger documentation.
- Add role-based authorization.
- Improve structured logging and monitoring.
- Add CI/CD using GitHub Actions.
- Expand integration and end-to-end test coverage.
- Add frontend unit and integration tests.

---

## Author

**Suraj Chauhan**

GitHub: https://github.com/chauhansuraj05

Project: https://github.com/chauhansuraj05/ShopSphere

---

ShopSphere is a practical full-stack engineering project developed to demonstrate Java backend development, React frontend development, REST API design, microservices communication, database integration, authentication and payment gateway integration.
