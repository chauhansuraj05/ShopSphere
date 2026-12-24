
# ShopSphere Frontend – React E-Commerce Application

The ShopSphere Frontend is a React-based e-commerce application built using JavaScript and Vite.

It provides a customer-facing interface for browsing products, managing a shopping cart, registering an account, logging in, placing orders and viewing order details.

The frontend communicates with ShopSphere's Spring Boot microservices through REST APIs.

## Features

### Customer Authentication
- Customer registration.
- Customer login.
- JWT-based authentication.
- Authentication state management using React Context.
- Protected routes for authenticated customers.
- Session restoration using refresh tokens.
- Customer profile page.
- Logout functionality.

### Product Browsing
- Retrieve products from the Product Service.
- Display product information.
- Show product prices and stock availability.
- Add available products to the shopping cart.

### Shopping Cart
- Add products to the cart.
- Increase or decrease product quantity.
- Remove products from the cart.
- Calculate cart item count.
- Calculate cart total.
- Save and restore cart data using browser local storage.
- Validate stock limits before adding or increasing quantities.

### Order Management
- Place customer orders through the Order Service.
- View customer order history.
- Display order status and date.
- View individual order details.
- Display purchased products, quantities and subtotals.

### Payment Integration
The backend Payment Service provides Razorpay-related APIs and checkout details.

The customer-facing Razorpay checkout integration is still under development.

Creating a payment record or gateway order does not by itself confirm successful payment capture.

---

## Technology Stack

| Technology | Purpose |
|---|---|
| React 19 | User interface development |
| JavaScript | Frontend programming |
| React Router | Client-side routing |
| Vite | Development server and build tool |
| HTML5 | Application structure |
| CSS3 | Styling and responsive layouts |
| Fetch API | Backend HTTP communication |
| Context API | Shared authentication state |
| localStorage | Shopping cart persistence |
| sessionStorage | Refresh-token session storage |
| npm | Dependency management |

---

## Application Architecture

The frontend communicates with the ShopSphere backend services using HTTP requests.

```text
                 Customer
                    |
                    v
             React Frontend
               Port 5173
                    |
          +---------+----------+
          |         |          |
          v         v          v
       Auth API  Order API  Product API
          |         |          |
          v         v          v
       Gateway   Gateway   Product Service
        :8082     :8082       :8083
          |
          +------ Auth Service
          |         :8081
          |
          +------ Order Service
                    :8084

             Payment Service
                  :8085
                    |
                 Razorpay
```

**Current API connection details:**

| Frontend functionality | Backend URL |
|---|---|
| Authentication | `http://localhost:8082/api/auth` |
| Orders | `http://localhost:8082/api/orders` |
| Products | `http://localhost:8083/products` |
| Payment APIs | `http://localhost:8085/payments` |

The frontend currently retrieves products directly from Product Service. Authentication and order operations use the API Gateway.

Payment API integration into the customer-facing frontend is not yet complete.

---

## Project Structure

```text
shopsphere-frontend/
|
+-- public/
|   +-- favicon.svg
|   +-- icons.svg
|
+-- src/
|   |
|   +-- assets/
|   |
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
|   +-- App.css
|   +-- index.css
|   +-- main.jsx
|
+-- index.html
+-- package.json
+-- package-lock.json
+-- vite.config.js
+-- README.md
```

---

## Application Routes

The application uses React Router for client-side navigation.

| Route | Page | Access |
|---|---|---|
| `/` | Home Page | Public |
| `/products` | Products Page | Public |
| `/login` | Login Page | Public |
| `/register` | Registration Page | Public |
| `/cart` | Shopping Cart | Protected |
| `/profile` | Customer Profile | Protected |
| `/orders` | Customer Orders | Protected |
| `/orders/:orderId` | Order Details | Protected |
| Other routes | Not Found Page | Public |

Protected routes require customer authentication.

---

## Important React Concepts Used

### 1. Components

Components are reusable parts of the user interface.

Examples:
- `ShopHeader`
- `ProductCard`
- `Cart`
- `ProtectedRoute`

### 2. React State

The `useState` Hook is used to manage changing application data.

Examples:
- Product list.
- Shopping cart items.
- Loading indicators.
- Error messages.
- Order information.

### 3. useEffect

The `useEffect` Hook is used for operations such as retrieving products and customer orders from backend APIs.

### 4. Context API

`AuthContext` provides shared authentication information and functions to components without passing the same props through every component.

### 5. React Router

React Router handles navigation between application pages without requiring a complete browser page reload.

### 6. Protected Routes

`ProtectedRoute` prevents unauthenticated customers from accessing protected pages.

---

## Authentication Flow

The frontend uses the Auth Service through the API Gateway.

### Login Process

1. Customer enters email and password.
2. React sends login credentials to the backend.
3. Auth Service authenticates the customer.
4. Backend returns access and refresh tokens.
5. Frontend stores the authentication state.
6. Customer information is retrieved from the protected `/auth/me` endpoint.
7. Protected pages become available.

### Token Storage

The current implementation stores:
- Access token in React application state.
- Refresh token in browser `sessionStorage`.
- Customer information in React application state.

The refresh token is not stored in `localStorage`.

**Security note:** Browser storage has security limitations, especially if malicious JavaScript executes on the page. A production security review should consider stronger token-storage approaches and protections against cross-site scripting.

---

## Shopping Cart Flow

1. Customer opens the Products Page.
2. Frontend retrieves products from Product Service.
3. Customer adds an available product to the cart.
4. React updates cart state.
5. Cart changes are saved in `localStorage`.
6. Customer updates quantities or removes products.
7. Frontend calculates the displayed cart total.
8. Customer selects Place Order.
9. Frontend sends an order request to the Order Service through the API Gateway.
10. After successful order creation, the cart is cleared.
11. Customer is redirected to order history.

The frontend cart total is for display purposes. The backend must remain responsible for validating product prices, stock and order amounts.

---

## Getting Started

### Prerequisites

Install:

- Node.js (compatible with the Vite version in `package.json`).
- npm.
- Git.
- IntelliJ IDEA or VS Code.
- ShopSphere backend services for API integration testing.

### 1. Clone the repository

```bash
git clone https://github.com/chauhansuraj05/ShopSphere.git
```

### 2. Navigate to the frontend

```bash
cd ShopSphere/shopsphere-frontend
```

### 3. Install dependencies

```bash
npm install
```

### 4. Start the development server

```bash
npm run dev
```

Open the application:

```text
http://localhost:5173
```

---

## Available Commands

### Start Development Server

```bash
npm run dev
```

### Create Production Build

```bash
npm run build
```

### Run Lint Checks

```bash
npm run lint
```

### Preview Production Build

```bash
npm run preview
```

---

## Backend Requirements

The frontend requires the relevant backend services to be running for full functionality.

| Service | Port |
|---|---:|
| Auth Service | 8081 |
| API Gateway | 8082 |
| Product Service | 8083 |
| Order Service | 8084 |
| Payment Service | 8085 |

Ensure PostgreSQL is configured and the relevant backend databases are available.

The backend API CORS configuration must allow requests from:

```text
http://localhost:5173
```

---

## Testing Checklist

Use this checklist when manually verifying the frontend.

- [ ] Home page loads.
- [ ] Product list loads from Product Service.
- [ ] Product information displays correctly.
- [ ] Customer registration works.
- [ ] Customer login works.
- [ ] Authenticated customer can open profile.
- [ ] Protected pages redirect unauthenticated customers.
- [ ] Cart accepts available products.
- [ ] Cart quantities respect stock limits.
- [ ] Cart persists after page refresh.
- [ ] Customer can place an order.
- [ ] Cart clears after successful order creation.
- [ ] Customer order history loads.
- [ ] Individual order details load.
- [ ] Logout clears the local authentication session.
- [ ] Invalid routes display the Not Found Page.

---

## Current Development Status

| Feature | Status |
|---|---|
| React application setup | Implemented |
| React Router | Implemented |
| Customer registration | Implemented |
| Customer login | Implemented |
| Authentication Context | Implemented |
| Protected routes | Implemented |
| Product listing | Implemented |
| Shopping cart | Implemented |
| Order placement | Implemented |
| Order history | Implemented |
| Order details | Implemented |
| Razorpay checkout UI | In progress |

---

## Future Enhancements

- Complete customer-facing Razorpay checkout.
- Add payment status and order confirmation UI.
- Add product search and filtering to the frontend.
- Add product review and rating UI.
- Add customer account editing.
- Add improved responsive layouts.
- Add frontend unit and integration tests.
- Improve loading states and error handling.
- Introduce centralized API configuration.
- Add frontend deployment configuration.

---

## Author

**Suraj Chauhan**

GitHub: https://github.com/chauhansuraj05

Project: [ShopSphere – E-Commerce Microservices](https://github.com/chauhansuraj05/ShopSphere)

---

**ShopSphere Frontend** is developed as part of a practical full-stack engineering project to demonstrate React development, REST API integration, authentication, state management and microservices-based e-commerce workflows.
s