# Run and Interview Demo Checklist

## Before the interview

1. Start MySQL from XAMPP (or your installed MySQL service).
2. Confirm the database `ecommerce` exists and the configured port matches `DB_URL` in `application.properties` (default port: `3307`).
3. Open the project in Spring Tools Suite and wait for Maven dependencies to finish resolving.
4. In Run Configurations → Spring Boot App → Environment, add:
   - `ADMIN_EMAIL=your-admin-email`
   - `ADMIN_PASSWORD=your-admin-password`
   - Optional database overrides: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
5. Run `ProductApp2Application.java` as a Spring Boot App.
6. Confirm the console shows that Tomcat started on port 8080 and the application started successfully.

## Demo sequence (about 5–7 minutes)

1. **Storefront:** Open `http://localhost:8080/` and show product cards, product details and the search field.
2. **Search:** Search for a product using the header search; the application opens `/products?keyword=...`.
3. **Customer account:** Register a new test customer, then log in. Explain that customer passwords are stored as BCrypt hashes.
4. **Cart:** Add a product, open the cart, increase/decrease quantity and show that the service checks available inventory.
5. **Checkout:** Enter a delivery address and place an order. Show the confirmation page and My Orders.
6. **Order persistence:** Explain that checkout saves an Order and its OrderItem rows, snapshots the purchase price, decreases stock and clears the cart in one transaction.
7. **Admin access control:** Log out of admin (or use a private browser window) and open `http://localhost:8080/admin/product/show`. The interceptor should redirect to `/admin/login`.
8. **Admin panel:** Sign in using the environment credentials. Show dashboard counts, category/brand/product lists and Manage Orders.
9. **Order update:** Move an order through `PLACED → CONFIRMED → SHIPPED → DELIVERED`; show the new status in My Orders. To cancel, cancel only before shipping; stock is restored when cancellation is accepted.

## Ensure demo data exists

- At least one category and one brand.
- At least one product with status `Active`, positive `productQty`, selling price, and images.
- A test customer account whose password you know.
- One test order if you want to demonstrate order management immediately.

Do not show real passwords, environment-variable screens, private customer information or the MySQL root password during the interview.

## Honest feature boundary

The current application includes the customer catalogue/account/cart/checkout/order-history flow and an admin catalogue/order-management flow. It does **not** currently include a payment gateway, live courier integration, email/SMS notifications, reviews/ratings or a production deployment. Describe these as future enhancements, not completed features.

## Build verification

From the project folder on Windows, run:

```bat
mvnw.cmd test
```

Then run:

```bat
mvnw.cmd spring-boot:run
```

The code archive was source/template-checked here, but a fresh Maven build could not be executed in this workspace because Maven was unavailable and the wrapper distribution could not be downloaded. A successful local run on your laptop is the final verification step before saying that the updated build passed.
