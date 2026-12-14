# Gavai Swad — Project Overview

## Purpose

Gavai Swad is a full-stack shopping application for a traditional food and agro-products storefront. It separates the customer shopping journey from the administration workflows used to manage catalogue records and orders.

## Main workflows

### Customer

1. Open the storefront and browse the product catalogue.
2. Search for a product or open a product detail page.
3. Register or sign in to an account.
4. Add products to the shopping cart and adjust quantities.
5. Continue to checkout, provide delivery details and place an order.
6. View order confirmation and order history.

### Admin

1. Open `/admin/login` and authenticate with credentials supplied through environment variables.
2. View the dashboard summary.
3. Create and maintain categories and brands.
4. Add, edit and remove products, including image uploads.
5. View customer orders and update their status.

## Architectural responsibilities

| Layer | Responsibility |
|---|---|
| Thymeleaf templates | Render customer and admin pages |
| Spring MVC controllers | Handle HTTP routes, form submissions and navigation |
| Service classes | Apply application rules for customers, products, carts and orders |
| Spring Data JPA repositories | Persist and retrieve entity data |
| JPA entities | Represent customers, categories, brands, products, carts and orders |
| MySQL | Store application records |
| Railway | Host the demo application and managed MySQL service |

## Key source packages

- `controller`: request handling for storefront, customer accounts, products, cart, orders, admin and payment routes.
- `service`: application and business logic.
- `repository`: persistence interfaces.
- `model/entity`: JPA-mapped domain entities.
- `security`: admin authentication interceptor.
- `config`: MVC configuration.

## Important routes

| Route | Purpose |
|---|---|
| `/` | Storefront homepage |
| `/products` | Product catalogue |
| `/product/{id}` | Product detail |
| `/register` | Customer registration |
| `/login` | Customer login |
| `/cart` | Shopping cart |
| `/checkout` | Checkout page |
| `/my-orders` | Customer order history |
| `/admin/login` | Admin sign-in |
| `/admin/dashboard` | Admin dashboard |
| `/admin/category/show` | Category management list |
| `/admin/brand/show` | Brand management list |
| `/admin/product/show` | Product management list |
| `/admin/orders` | Admin order management |

## Configuration and data safety

Database and admin credentials are provided as environment variables. Do not commit local `.env` files, production secrets, database dumps, customer records or real payment credentials. Product image storage should use durable storage in hosted environments if images must persist through redeployments.
