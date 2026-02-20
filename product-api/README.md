# 🛒 Product API

A production-ready **RESTful CRUD API** built with **Java 17 + Spring Boot 3**, featuring JWT authentication, role-based access control, Swagger UI, and Docker support.

---

## 🏗️ Architecture Overview

```
Client (Postman / Browser)
        │
        ▼
   JwtAuthFilter         ← Validates Bearer token on every request
        │
        ▼
   ProductController     ← Receives HTTP requests, calls service
   AuthController
        │
        ▼
   ProductServiceImpl    ← Business logic, maps entities ↔ DTOs
   AuthServiceImpl
        │
        ▼
   ProductRepository     ← JPA queries to PostgreSQL
   ItemRepository
   AppUserRepository
        │
        ▼
   PostgreSQL Database
```

### Package Structure

```
com.product.api
├── config/
│   ├── SecurityConfig.java       ← JWT filter chain, CORS, role rules
│   ├── OpenApiConfig.java        ← Swagger UI with auth button
│   └── AsyncConfig.java          ← Thread pool for @Async methods
│
├── controller/
│   ├── AuthController.java       ← /api/v1/auth/** (public)
│   └── ProductController.java    ← /api/v1/products/** (secured)
│
├── dto/
│   ├── ApiResponse.java          ← Standard response wrapper { success, message, data }
│   ├── AuthDto.java              ← LoginRequest, RegisterRequest, AuthResponse, RefreshRequest
│   ├── ProductRequest.java       ← Input for create/update
│   ├── ProductResponse.java      ← Output for product data
│   ├── ItemRequest.java          ← Input for adding items
│   └── ItemResponse.java         ← Output for item data
│
├── entity/
│   ├── Product.java              ← product table (@Entity)
│   ├── Item.java                 ← item table (@Entity)
│   └── AppUser.java              ← app_user table (@Entity)
│
├── exception/
│   ├── ResourceNotFoundException.java   ← 404 errors
│   └── GlobalExceptionHandler.java      ← Catches all errors → JSON response
│
├── repository/
│   ├── ProductRepository.java    ← JPA + custom search query
│   ├── ItemRepository.java       ← findByProductId
│   └── AppUserRepository.java    ← findByUsername, findByRefreshToken
│
├── security/
│   ├── JwtService.java           ← Create/validate JWT tokens
│   ├── JwtAuthFilter.java        ← Intercepts requests, validates token
│   └── UserDetailsServiceImpl.java ← Loads user from DB for Spring Security
│
└── service/
    ├── ProductService.java       ← Interface
    ├── AuthService.java          ← Interface
    └── impl/
        ├── ProductServiceImpl.java  ← CRUD logic
        └── AuthServiceImpl.java     ← Login, register, refresh, logout logic
```

---

## 🚀 API Endpoints

### 🔓 Authentication (no token needed)

| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/v1/auth/register` | Create a new account |
| POST | `/api/v1/auth/login` | Login and receive JWT tokens |
| POST | `/api/v1/auth/refresh` | Get new access token using refresh token |
| POST | `/api/v1/auth/logout` | Invalidate refresh token |

### 🔐 Products (JWT required)

| Method | URL | Role | Description |
|--------|-----|------|-------------|
| GET | `/api/v1/products` | USER/ADMIN | Get all products (paginated, searchable) |
| GET | `/api/v1/products/{id}` | USER/ADMIN | Get single product with items |
| POST | `/api/v1/products` | USER/ADMIN | Create a product |
| PUT | `/api/v1/products/{id}` | USER/ADMIN | Update a product |
| DELETE | `/api/v1/products/{id}` | **ADMIN only** | Delete a product |
| GET | `/api/v1/products/{id}/items` | USER/ADMIN | Get items for a product |
| POST | `/api/v1/products/{id}/items` | USER/ADMIN | Add item to a product |

### 📄 Pagination Parameters

```
GET /api/v1/products?page=0&size=10&sortBy=productName&sortDir=asc&search=laptop
```

---

## 📬 Standard Response Format

**Success:**
```json
{
  "success": true,
  "message": "Product created successfully",
  "data": { "id": 1, "productName": "Laptop", "createdBy": "admin" },
  "timestamp": "2024-06-01T10:30:00"
}
```

**Error:**
```json
{
  "success": false,
  "message": "Validation failed",
  "errors": { "productName": "Product name is required" },
  "timestamp": "2024-06-01T10:30:00"
}
```

---

## ⚙️ Setup Instructions

### Prerequisites

- Java 17+
- Maven 3.8+
- Docker & Docker Compose

---

### ▶️ Option 1: Docker Compose (Recommended — easiest)

```bash
# 1. Clone the repo
git clone https://github.com/YOUR_USERNAME/product-api.git
cd product-api

# 2. Start both app + database
docker-compose up --build

# App: http://localhost:8080
# Swagger: http://localhost:8080/swagger-ui.html
```

---

### ▶️ Option 2: Run Locally (PostgreSQL must be running)

```bash
# 1. Create database
createdb productdb

# 2. Set environment variables (or edit application.properties)
export DB_HOST=localhost
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export JWT_SECRET=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970

# 3. Run
mvn spring-boot:run
```

---

### 🧪 Run Tests

```bash
# All tests (uses H2 in-memory DB — no PostgreSQL needed)
mvn test
```

---

## 🔐 How to Test the API (Step by Step)

### Step 1: Register
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password123","role":"ROLE_ADMIN"}'
```

### Step 2: Login — copy the `accessToken`
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password123"}'
```

### Step 3: Use token to call products
```bash
curl http://localhost:8080/api/v1/products \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN_HERE"
```

### Step 4: Create a product
```bash
curl -X POST http://localhost:8080/api/v1/products \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"productName":"Gaming Laptop"}'
```

### Step 5: Open Swagger UI
Navigate to: **http://localhost:8080/swagger-ui.html**
Click **Authorize** → paste your access token → test all endpoints from browser.

---

## 🔒 Security Details

| Feature | Detail |
|---------|--------|
| Password Hashing | BCrypt (one-way, salted) |
| Access Token | JWT, expires in 15 minutes |
| Refresh Token | UUID, expires in 7 days, stored in DB |
| Token Rotation | New refresh token issued on every refresh |
| Logout | Clears refresh token from DB |
| Session | Stateless — no cookies, no server sessions |
| Role-Based | ROLE_USER (CRUD), ROLE_ADMIN (+ DELETE) |

---

## 🐳 Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_HOST` | `localhost` | PostgreSQL hostname |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `productdb` | Database name |
| `DB_USERNAME` | `postgres` | DB username |
| `DB_PASSWORD` | `postgres` | DB password |
| `JWT_SECRET` | (base64 key) | JWT signing secret — change in production! |
| `ALLOWED_ORIGINS` | `http://localhost:3000,...` | CORS allowed frontend URLs |
