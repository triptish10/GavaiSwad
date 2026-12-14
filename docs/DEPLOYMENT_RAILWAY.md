# Railway Deployment Notes

The live storefront is hosted at <https://gavaiswad-production.up.railway.app/>.

## Railway services

1. Keep the application as a Spring Boot service connected to the GitHub repository.
2. Add a Railway MySQL service in the same project/environment.
3. In the **GavaiSwad application service** variables, configure the database connection and admin credentials.
4. Ensure the application listens on Railway's injected `PORT` (the project config defaults to `8080`).
5. Generate a public domain for the application service on port `8080`.

## Variables

Use Railway's reference-variable picker for the MySQL service. Do not paste real credentials into README or GitHub.

```text
DB_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=${{MySQL.MYSQLUSER}}
DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}
ADMIN_EMAIL=your-admin-email
ADMIN_PASSWORD=your-strong-admin-password
```

Optional:

```text
UPLOAD_DIR=/data/uploads
RAZORPAY_KEY_ID=rzp_test_...
RAZORPAY_KEY_SECRET=...
```

Only set `UPLOAD_DIR=/data/uploads` after attaching a Railway Volume mounted at `/data`, or replace it with another durable storage solution. The app maps `/uploads/**` to the configured upload directory. Without persistent storage, uploaded images may not survive a container replacement.

For Razorpay, use Test Mode credentials first. A payment is not confirmed merely because the payment popup opens; the backend verifies the signature, order ID, amount and captured status.

## Post-deployment checklist

- Confirm the latest deployment is **Active** and inspect Deploy Logs for `Started ProductApp2Application`.
- Open `/` and `/admin/login` on the public domain.
- Sign in with the admin credentials stored in the service variables.
- Verify category, brand, product and order pages.
- Add a test product and verify its image URL remains accessible after a redeploy if persistence is expected.
- Register a test customer and validate catalogue, cart and Cash on Delivery order flow.
- Keep Razorpay payment tests in Test Mode until payment and webhook/transaction handling are fully validated.
- Never commit Railway variables, MySQL passwords, Razorpay secrets or customer/order exports.
