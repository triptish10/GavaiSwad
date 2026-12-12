# Gavai Swad – E-Commerce Web Application

A Java Spring Boot + Thymeleaf + MySQL e-commerce application for Gavai Swad Agro Products.

## Technology Stack
- Java 21
- Spring Boot 4.1.x (see `pom.xml`)
- Spring MVC and Thymeleaf
- Spring Data JPA / Hibernate
- MySQL
- HTML5, CSS3, JavaScript and Bootstrap 5
- Maven

## Main Modules
### Customer
- Customer registration with BCrypt password hashing
- Customer login/logout using an HTTP session
- Product catalogue, product details and keyword search
- Shopping cart with quantity updates and stock validation
- Checkout with delivery-address validation
- Order confirmation and order history

### Administrator
- Admin login using environment-configured credentials
- Central interceptor protecting `/admin/**` routes
- Dashboard with live counts for categories, brands, products and orders
- Category, brand and product management
- Product image upload (JPG, PNG, WEBP; 5 MB per file by default)
- Order listing and status updates

### Order and Inventory
- Checkout creates an order and immutable order-item rows
- Unit price and subtotal are stored at purchase time
- Stock is checked and reduced in the same database transaction
- Cancelling an order restores the sold quantity once

## Local Setup
1. Install JDK 21 and MySQL.
2. Create a database named `ecommerce`.
3. Confirm the MySQL port. The default connection in this project is port `3307`; set `DB_URL` if yours differs.
4. Set the following environment variables before running:
   - `ADMIN_EMAIL` – administrator email
   - `ADMIN_PASSWORD` – administrator password
   - Optional: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `UPLOAD_DIR`
5. Import the Maven project into Spring Tools Suite / IntelliJ.
6. Run `ProductApp2Application.java` as a Spring Boot application.
7. Open `http://localhost:8080/` for the storefront.
8. Open `http://localhost:8080/admin/login` for admin access.

Do not put real credentials in source control. `spring.jpa.hibernate.ddl-auto=update` is used for the local learning project; production deployments should use managed schema migrations and backups.

## Interview Demo Flow
1. Open the storefront and search for a product.
2. Register or log in as a customer.
3. Browse product details and add a product to the cart.
4. Increase/decrease quantity and show stock validation.
5. Checkout using a valid delivery address and place the order.
6. Open My Orders and show the persisted order items and status.
7. Log out and open `/admin/product/show` directly to show that the interceptor redirects to admin login.
8. Log in as admin, show the dashboard counts, categories, brands, products and orders.
9. Update an order status and show the updated status in My Orders.

## Important Scope Notes
- No payment gateway is currently integrated. Orders in this build are recorded as placed; they are not online payments.
- External courier tracking, email/SMS notifications, reviews and production deployment are not included in the verified local flow.
- Product uploads are written to the configured local directory. A deployed instance should use persistent object storage or a durable volume.
- Admin authentication uses environment-configured credentials for this learning project. A production system should use a proper identity store, password hashing, role management, CSRF protection and audited authorization.

## Build
Use `./mvnw test` or `./mvnw package` (Windows: `mvnw.cmd test` / `mvnw.cmd package`). The build requires Maven dependencies to be available from Maven Central or the local Maven cache.
