<div align="center">

# Gavai Swad — Online Store & Admin Management System

**A full-stack e-commerce application for traditional homemade food and agro products.**

[![Live Demo](https://img.shields.io/badge/Live%20Demo-Railway-7B2CF5?logo=railway&logoColor=white)](https://gavaiswad-production.up.railway.app/)
[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/Database-MySQL-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Thymeleaf](https://img.shields.io/badge/View-Thymeleaf-005F0F?logo=thymeleaf&logoColor=white)](https://www.thymeleaf.org/)

[Live Storefront](https://gavaiswad-production.up.railway.app/) · [GitHub Repository](https://github.com/triptish10/GavaiSwad)

</div>

![Gavai Swad storefront](docs/screenshots/storefront-homepage.jpg)

## Overview

Gavai Swad is a full-stack e-commerce web application designed to bring traditional homemade food and agro-based products online.

The platform provides a seamless shopping experience for customers and a dedicated admin dashboard for managing products, categories, brands, inventory and customer orders.

Built using Java, Spring Boot, Spring MVC, Thymeleaf, Spring Data JPA, Hibernate and MySQL, the application demonstrates full-stack development, database integration, authentication and e-commerce workflows.

## Project Highlights

- Full-stack e-commerce application with customer and admin modules.
- Secure customer authentication with BCrypt password hashing.
- Product catalogue with category-based browsing and search.
- Shopping cart, checkout and order management.
- Admin dashboard for managing products, categories and brands.
- Inventory validation and stock updates during order processing.
- Razorpay payment integration endpoints with Test Mode configuration.

## Features

### Customer storefront
- Responsive storefront and product catalogue with category browsing and product detail pages.
- Keyword-based product search.
- Customer registration, login and session-based account access.
- Shopping cart with quantity updates and item removal.
- Checkout with delivery details, stock validation and order placement.
- Order confirmation and customer order history.

### Admin portal
- Admin login configured through environment variables.
- An MVC interceptor protects `/admin/**` routes and redirects unauthenticated requests to the admin login page.
- Dashboard overview for category, brand, product and order counts.
- Category, brand and product management, including product image uploads.
- Order listing and order-status management.

### Payments and inventory
- Razorpay order-creation and payment-verification endpoints are present in the codebase. Razorpay Test Mode credentials are required to exercise this flow; a successful live payment has **not** been claimed as verified.
- Checkout logic validates available stock, stores order-item price snapshots and updates inventory as part of order processing.

## Live demo

- Storefront: <https://gavaiswad-production.up.railway.app/>
- Admin login page: <https://gavaiswad-production.up.railway.app/admin/login>

The admin page requires credentials configured by the project owner. Do not share or publish admin credentials.

## Screenshots

### Customer experience

| Storefront | Product catalogue |
|---|---|
| ![Storefront](docs/screenshots/storefront-homepage.jpg) | ![Product catalogue](docs/screenshots/product-catalog.jpg) |

| Shopping cart |
|---|
| ![Shopping cart](docs/screenshots/shopping-cart.jpg) |

### Admin experience

| Admin login | Admin dashboard |
|---|---|
| ![Admin login](docs/screenshots/admin-login.jpg) | ![Admin dashboard](docs/screenshots/admin-dashboard.jpg) |

| Category management | Product management |
|---|---|
| ![Category management](docs/screenshots/category-management.jpg) | ![Product management](docs/screenshots/product-management.jpg) |

| Order management |
|---|
| ![Order management](docs/screenshots/order-management.jpg) |

*Screenshots are from the deployed application. Personal account and delivery details have been obscured for privacy.*

## Technology stack

| Layer | Technologies |
|---|---|
| Language | Java 21 |
| Backend | Spring Boot 4.1.0, Spring MVC |
| View layer | Thymeleaf, HTML5, CSS3, JavaScript, Bootstrap |
| Persistence | Spring Data JPA, Hibernate |
| Database | MySQL |
| Authentication | HTTP sessions, BCrypt for customer passwords, environment-configured admin credentials |
| Payments | Razorpay Java SDK (Test Mode configuration required) |
| Build | Maven Wrapper |
| Hosting | Railway |

## Application architecture

```mermaid
flowchart LR
    C[Customer Browser] --> MVC[Spring MVC and Thymeleaf]
    A[Admin Browser] --> MVC
    MVC --> CTRL[Controllers]
    CTRL --> SVC[Service Layer]
    SVC --> REPO[Spring Data JPA Repositories]
    REPO --> DB[(MySQL Database)]
    CTRL --> IMG[Product Image Storage]
    CTRL --> PAY[Razorpay API - optional]
```

### Main source structure

```text
src/main/java/com/softpro/GavaiSwad/
├── config/         # MVC configuration
├── controller/     # Customer, admin, product, cart, order and payment routes
├── helper/         # Shared helpers
├── model/entity/   # JPA entities
├── repository/     # Spring Data repositories
├── security/       # Admin route interceptor
└── service/        # Application and business logic

src/main/resources/
├── templates/
│   ├── admin/      # Admin pages and reusable fragments
│   └── customer/   # Storefront, account, cart and checkout pages
├── static/         # CSS, JavaScript and bundled product assets
└── application.properties
```

For route notes, setup diagrams and additional context, see [`docs/PROJECT_OVERVIEW.md`](docs/PROJECT_OVERVIEW.md).

## Run locally

### Prerequisites
- JDK 21
- MySQL Server
- Git

### 1. Clone the repository

```bash
git clone https://github.com/triptish10/GavaiSwad.git
cd GavaiSwad
```

### 2. Create the database

```sql
CREATE DATABASE ecommerce;
```

The current local default JDBC URL uses MySQL on port `3307`. Change `DB_URL` if your MySQL server uses a different port.

### 3. Configure environment variables

Use [`.env.example`](.env.example) as a reference. Spring Boot does not automatically load a plain `.env` file; configure these values in your terminal, operating-system environment, or IDE Run Configuration.

**Windows PowerShell**

```powershell
$env:DB_URL="jdbc:mysql://localhost:3307/ecommerce?useSSL=false&serverTimezone=UTC"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:ADMIN_EMAIL="admin@example.com"
$env:ADMIN_PASSWORD="use-a-long-unique-password"
# Optional: $env:UPLOAD_DIR="src/main/resources/static/uploads"
# Optional Razorpay Test Mode keys:
# $env:RAZORPAY_KEY_ID="rzp_test_xxxxx"
# $env:RAZORPAY_KEY_SECRET="your_test_secret"
```

**macOS / Linux**

```bash
export DB_URL="jdbc:mysql://localhost:3307/ecommerce?useSSL=false&serverTimezone=UTC"
export DB_USERNAME="root"
export DB_PASSWORD="your_mysql_password"
export ADMIN_EMAIL="admin@example.com"
export ADMIN_PASSWORD="use-a-long-unique-password"
```

### 4. Run the application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS / Linux:

```bash
./mvnw spring-boot:run
```

### 5. Open the application

- Storefront: `http://localhost:8080/`
- Admin login: `http://localhost:8080/admin/login`

## Configuration reference

| Variable | Required | Purpose |
|---|---:|---|
| `DB_URL` | Yes | JDBC URL for the MySQL database |
| `DB_USERNAME` | Yes | MySQL username |
| `DB_PASSWORD` | Yes | MySQL password |
| `ADMIN_EMAIL` | Yes for admin access | Admin login email |
| `ADMIN_PASSWORD` | Yes for admin access | Admin login password |
| `UPLOAD_DIR` | Recommended for persistent uploads | Writable directory for uploaded product images |
| `RAZORPAY_KEY_ID` | Optional | Razorpay Test Mode key ID |
| `RAZORPAY_KEY_SECRET` | Optional | Razorpay Test Mode key secret; server-side only |

Never commit real passwords, API keys, database exports or customer records.

## Manual verification snapshot

The following workflows were manually exercised against the deployed demo during December 2026. This is a manual verification snapshot, not a claim of comprehensive automated test coverage.

| Area | Observed result |
|---|---|
| Storefront and product catalogue | Loads and displays Mango Pickle, Green Chilli Pickle and Jaggery |
| Product search and detail page | Tested successfully |
| Customer registration and login | Tested successfully |
| Shopping cart | Add-to-cart and cart display observed |
| Admin login and dashboard | Login works; dashboard shows category, brand, product and order counts |
| Admin catalogue | Category and product lists display the added records |
| Order management | Test order is displayed in the admin order view |
| Razorpay live payment | Not verified; configure and test with Razorpay Test Mode first |

See [`docs/TESTING.md`](docs/TESTING.md) for the verification notes and remaining checks.

## Deployment

The current demo is hosted on Railway. See [`docs/DEPLOYMENT_RAILWAY.md`](docs/DEPLOYMENT_RAILWAY.md) for environment-variable and storage guidance.

## Known limitations and production notes

- The current project uses `spring.jpa.hibernate.ddl-auto=update` for development convenience. Use reviewed database migrations and backups for production operations.
- Product uploads need a durable Railway Volume or external object storage if uploaded files must survive container replacement or redeployment.
- Admin credentials are supplied through environment variables. A production system should use a dedicated identity store, hashed admin credentials, role-based permissions, CSRF protection and audit logging.
- Configure and test Razorpay Test Mode before attempting real payments. Do not publish secret keys.
- Automated test coverage is limited; run the Maven test suite and manually validate customer/admin workflows before accepting changes.


---

<div align="center">

**Gavai Swad** · *Asli Swad, Ghar Jaisa*

[Live Website](https://gavaiswad-production.up.railway.app/) · [GitHub Repository](https://github.com/triptish10/GavaiSwad)

</div>
