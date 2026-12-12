# Gavai Swad – Full Stack Engineer Interview Notes

## 60-second project introduction
“Gavai Swad is a database-driven e-commerce web application built with Java 21, Spring Boot, Spring MVC, Thymeleaf and MySQL. It has two main sides: a customer storefront and an administrator area. Customers can register and log in, search and browse products, add items to a cart, check stock, place an order and view their order history. Administrators can manage categories, brands and products, view orders and update order statuses. I used Spring Data JPA and Hibernate for persistence, BCrypt for customer password hashing, HTTP sessions for login state, and a Spring MVC interceptor to protect admin routes.”

## Architecture
Browser → Spring MVC Controller → Service Layer → Spring Data JPA Repository → MySQL

Thymeleaf is the server-side view layer. Controllers handle HTTP requests and model attributes; services contain business rules; repositories handle database access; entity classes map to relational tables.

## Important flows to explain
### Customer login
1. Customer submits email and password.
2. `CustomerService` retrieves the account by email.
3. BCrypt verifies the submitted password against the stored hash.
4. On success, the session stores customer ID, name and email.
5. The session ID is rotated after authentication.

### Add to cart
1. The controller checks for a customer session.
2. `CartService` loads the customer and product.
3. It checks product status and available stock.
4. It creates a cart row or increments the existing row, subject to stock.

### Place order
1. The customer submits a delivery address.
2. `OrderService` loads the customer and cart within a transaction.
3. It validates each cart line and rechecks stock.
4. It creates an order and order-item rows, storing unit-price snapshots.
5. It decrements stock and clears the customer's cart.
6. If the transaction fails, database changes roll back together.

### Admin protection
1. `WebConfig` registers `AdminAuthInterceptor` for `/admin/**`.
2. The login route is allowed.
3. Other admin requests require `adminLoggedIn=true` in the HTTP session.
4. Unauthenticated requests are redirected to `/admin/login`.

## Database entities
Customer, Category, Brand, Product, Cart, Order and OrderItem. OrderItem keeps the purchased product, quantity, unit-price snapshot and subtotal so later price changes do not rewrite an earlier order.

## Likely interview questions
**Why Spring Boot?** It reduces boilerplate configuration and provides an integrated MVC, dependency-injection and data-access ecosystem.

**Why Thymeleaf instead of React?** This implementation uses server-rendered pages, keeping routing and views in one Spring Boot application. React could be introduced later as a separate frontend consuming REST APIs.

**What is JPA/Hibernate?** JPA is the persistence specification; Hibernate is the ORM implementation that maps Java entities to database tables and generates SQL for repository operations.

**What is a transaction in checkout?** Order creation, line-item creation, stock deduction and cart clearing must succeed or fail as one unit to avoid partial orders or incorrect stock.

**How is password security handled?** Customer passwords are stored as BCrypt hashes, not plaintext. Admin credentials are environment-configured in this prototype; production should use a managed identity system and hashed credentials.

**How do you prevent overselling?** The service checks current stock inside the transactional order flow and decrements stock as part of the same transaction. A production, high-concurrency version should use pessimistic/optimistic locking or an atomic conditional stock update to prevent race conditions.

**Is online payment implemented?** No. The current build records orders; a payment gateway and payment verification flow are future work. Do not claim that payments are implemented.

**What would you improve next?** Add DTO validation, CSRF protection, a dedicated role/identity service for administrators, automated integration tests, DB migrations, a persistent image store, a payment gateway and deployment monitoring.

## Be ready to demo
- Keep MySQL running and the database `ecommerce` available.
- Set `ADMIN_EMAIL` and `ADMIN_PASSWORD` in the IDE Run Configuration environment variables.
- Have one customer account available; its password must be the password originally registered through the app.
- Ensure at least one active product has stock greater than zero and category/brand records set.
- Test one complete order before interview, then reset test stock if needed.
- Never show real passwords, environment variables or private customer information.

## Honest status
The source was reviewed and patched for the flows above. This workspace could not complete a Maven build because Maven was not installed and the wrapper could not download its Maven distribution in this environment. Run `mvnw.cmd test` / `mvnw.cmd spring-boot:run` in your Windows development machine before claiming a fresh build passed. Test the customer and admin flows in the browser before the interview.
