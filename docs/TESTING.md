# Manual Testing Notes

These are manual checks reported during the December 2026 deployment and demo session. They are not a replacement for a repeatable automated test suite.

## Observed manual checks

| Feature | Observed outcome |
|---|---|
| Public homepage | Loads on the Railway demo URL |
| Product catalogue | Displays Mango Pickle, Green Chilli Pickle and Jaggery |
| Product search | Tested successfully |
| Product detail page | Opens successfully |
| Customer registration | Tested successfully |
| Customer login | Tested successfully |
| Cart | Add-to-cart action and cart display observed |
| Admin login | Admin sign-in reaches the dashboard |
| Dashboard summary | Shows category, brand, product and order counts |
| Category list | Shows Jaggery, Pickle and Vinegar categories |
| Product management | Shows the three configured products with images, prices and stock values |
| Order management | Shows a test order with item summary and current status |

## Before production use

- Add automated controller/service/repository tests for the critical paths.
- Test invalid form values, insufficient stock, empty carts and concurrent order attempts.
- Verify that product images remain available after a redeploy by using a persistent volume or object storage.
- Exercise Razorpay in Test Mode, including failed, cancelled, duplicate and signature-mismatch cases.
- Review admin authentication, session expiry, CSRF protection, rate limiting and audit logs.
- Back up the database and test restoration procedures.

## Payment status

Razorpay-related code and configuration hooks exist, but this documentation does not claim that a real live payment has been completed or verified. Use Test Mode credentials for development checks.
