# 💳 Wallet & Transaction Management System

> **Production-grade FinTech backend** built with Java + Spring Boot — wallet management, fund transfers, merchant operations, and JWT-secured REST APIs.

[![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=java)](https://www.java.com)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue?style=flat-square&logo=postgresql)](https://www.postgresql.org)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square&logo=docker)](https://www.docker.com)
[![Swagger](https://img.shields.io/badge/API%20Docs-Swagger%2FOpenAPI-85EA2D?style=flat-square&logo=swagger)](http://localhost:8080/swagger-ui.html)
[![JWT](https://img.shields.io/badge/Auth-JWT%20%2B%20RBAC-black?style=flat-square)](https://jwt.io)

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        CLIENT / POSTMAN                      │
└─────────────────────────┬───────────────────────────────────┘
                          │ HTTP Requests
                          ▼
┌─────────────────────────────────────────────────────────────┐
│              SPRING SECURITY FILTER CHAIN                    │
│         JWT Validation → Role Extraction → AuthContext       │
└─────────────────────────┬───────────────────────────────────┘
                          │
         ┌────────────────┼────────────────┐
         ▼                ▼                ▼
   ┌──────────┐    ┌──────────┐    ┌──────────────┐
   │  User     │    │  Wallet  │    │  Transaction │
   │Controller │    │Controller│    │  Controller  │
   └────┬─────┘    └────┬─────┘    └──────┬───────┘
        │               │                 │
        ▼               ▼                 ▼
   ┌──────────┐    ┌──────────┐    ┌──────────────┐
   │  User    │    │  Wallet  │    │  Transaction │
   │ Service  │    │ Service  │    │  Service     │
   └────┬─────┘    └────┬─────┘    └──────┬───────┘
        │               │         @Transactional
        ▼               ▼                 ▼
   ┌─────────────────────────────────────────────┐
   │            JPA REPOSITORIES                  │
   │   UserRepo · WalletRepo · TransactionRepo    │
   └─────────────────────┬───────────────────────┘
                         │
                         ▼
              ┌──────────────────┐
              │   PostgreSQL DB  │
              │  (Dockerised)    │
              └──────────────────┘
```

---

## ✨ Features

| Feature | Details |
|---|---|
| **Wallet Management** | Create, view, top-up, and debit wallets per user |
| **Fund Transfers** | ACID-compliant transfers between wallets with full rollback safety |
| **User Onboarding** | Register, login, profile management |
| **Merchant Operations** | Merchant-specific wallet flows and transaction history |
| **JWT Authentication** | Stateless auth with 24hr token expiry |
| **Role-Based Access** | 3 roles — Admin, Merchant, Customer — enforced on every endpoint |
| **Transaction History** | Paginated, filterable, cursor-based pagination for large datasets |
| **Centralised Error Handling** | `@ControllerAdvice` — standardised error contracts across all APIs |
| **API Documentation** | Full Swagger/OpenAPI 3.0 docs available at `/swagger-ui.html` |

---

## 🛠️ Tech Stack

```
Backend      : Java 17 · Spring Boot 3.x · Spring MVC · Spring Security
Auth         : JWT (JJWT library) · BCrypt password encryption
Data Access  : Spring Data JPA · Hibernate · PostgreSQL
Documentation: Swagger / OpenAPI 3.0
DevOps       : Docker · Docker Compose · Maven
Testing      : JUnit 5 · Mockito · Postman
```

---

## 🚀 Quick Start (One Command)

**Prerequisites:** Docker + Docker Compose installed

```bash
# 1. Clone the repository
git clone https://github.com/Sandarbh07/Wallet-Service.git
cd Wallet-Service

# 2. Start everything (app + PostgreSQL) with one command
docker-compose up --build

# 3. App runs at:
#    API Base URL  → http://localhost:8080/api
#    Swagger Docs  → http://localhost:8080/swagger-ui.html
```

---

## 📋 API Endpoints

### 🔐 Auth Endpoints
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/auth/register` | Register new user | Public |
| POST | `/api/auth/login` | Login → returns JWT | Public |
| POST | `/api/auth/refresh` | Refresh JWT token | Authenticated |

### 👤 User Endpoints
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/api/users/me` | Get current user profile | User/Admin |
| PUT | `/api/users/me/password` | Update password (BCrypt) | User |
| GET | `/api/users` | List all users | Admin only |

### 💳 Wallet Endpoints
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/wallets` | Create wallet for user | Admin/User |
| GET | `/api/wallets/{id}` | Get wallet by ID | Owner/Admin |
| GET | `/api/wallets/me` | Get current user's wallet | User |
| PUT | `/api/wallets/{id}/topup` | Top up wallet balance | Admin |

### 💸 Transaction Endpoints
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/transactions/transfer` | Fund transfer between wallets | User |
| GET | `/api/transactions/{id}` | Get transaction by ID | Owner/Admin |
| GET | `/api/transactions/history` | Paginated transaction history | User |
| GET | `/api/transactions/history?page=0&size=10` | Paginated + filtered history | User |

### 🏪 Merchant Endpoints
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/merchants/onboard` | Onboard new merchant | Admin |
| GET | `/api/merchants/{id}` | Get merchant details | Admin/Merchant |
| GET | `/api/merchants/{id}/transactions` | Merchant transaction history | Merchant/Admin |

> 📖 **Full interactive API documentation**: Run the app and open `http://localhost:8080/swagger-ui.html`

---

## 🔒 Security Design

```
1. User logs in → credentials validated → JWT generated (HS256, 24hr expiry)
2. Client sends JWT in: Authorization: Bearer <token>
3. JwtFilter (OncePerRequestFilter) intercepts every request:
   → Validates signature
   → Extracts userId + role from claims
   → Sets SecurityContext
4. @PreAuthorize annotations enforce role-based access per endpoint
5. Passwords stored as BCrypt hash (strength 10) — never plaintext
```

**Roles and permissions:**

| Role | Permissions |
|------|-------------|
| `ADMIN` | Full access — manage users, wallets, merchants, view all transactions |
| `MERCHANT` | View own wallet, view own transactions, receive payments |
| `CUSTOMER` | View own wallet, transfer funds, view own transaction history |

---

## 🧪 Key Technical Decisions

**Why `@Transactional` on fund transfers?**
Fund transfers involve two database writes — debit source wallet, credit destination wallet. If the credit fails after the debit succeeds, the system is left inconsistent. `@Transactional` with `rollbackFor = Exception.class` ensures both writes succeed atomically or both roll back. This is ACID compliance in practice.

**Why cursor-based pagination over offset?**
For financial history with tens of thousands of records, offset-based pagination (`OFFSET 10000`) requires the DB to scan and discard rows — performance degrades at scale. Cursor-based pagination using the last transaction's `created_at` timestamp as the cursor maintains O(1) performance regardless of dataset size.

**Why centralised exception handling?**
A `@ControllerAdvice` class (`GlobalExceptionHandler`) catches all exceptions across all controllers and returns a standardised `ApiError` response (`{ timestamp, status, message, errorCode }`). This means every API in the system returns errors in the same format — essential for frontend and mobile client integration.

---

## 📁 Project Structure

```
src/
├── main/java/com/sandarbh/walletservice/
│   ├── config/
│   │   ├── SecurityConfig.java        # Spring Security config
│   │   └── SwaggerConfig.java         # OpenAPI config
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── UserController.java
│   │   ├── WalletController.java
│   │   ├── TransactionController.java
│   │   └── MerchantController.java
│   ├── service/
│   │   ├── AuthService.java
│   │   ├── UserService.java
│   │   ├── WalletService.java         # @Transactional fund transfers here
│   │   └── TransactionService.java
│   ├── repository/
│   │   ├── UserRepository.java
│   │   ├── WalletRepository.java
│   │   └── TransactionRepository.java
│   ├── model/
│   │   ├── User.java
│   │   ├── Wallet.java
│   │   └── Transaction.java
│   ├── security/
│   │   ├── JwtFilter.java             # OncePerRequestFilter
│   │   └── JwtUtil.java
│   └── exception/
│       ├── GlobalExceptionHandler.java # @ControllerAdvice
│       └── custom exceptions...
└── resources/
    └── application.properties
```

---

## 🐳 Docker Setup

```yaml
# docker-compose.yml — what it runs:
services:
  app:
    build: .
    ports: ["8080:8080"]
    depends_on: [postgres]
    environment:
      - DB_URL=jdbc:postgresql://postgres:5432/walletdb
      - JWT_SECRET=${JWT_SECRET}

  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: walletdb
      POSTGRES_USER: walletuser
      POSTGRES_PASSWORD: walletpass
    volumes:
      - pgdata:/var/lib/postgresql/data
```

---

## 👨‍💻 About the Developer

**Sandarbh Dongare** — Backend Developer, Pune

- 💼 LinkedIn: [linkedin.com/in/sandarbh-dongare](https://www.linkedin.com/in/sandarbh-dongare)
- 🐙 GitHub: [github.com/Sandarbh07](https://github.com/Sandarbh07)
- 🌐 Live Project: [flixfusion.xyz](https://flixfusion.xyz)
- 📧 sandarbhdongare89@gmail.com

> *This project was built during my role as a Backend Developer at Finmatrix (FinTech startup, Pune) and reflects the production patterns I apply daily.*

---

## 📄 License

MIT License — feel free to use this as a reference for your own projects.
