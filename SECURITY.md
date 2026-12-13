# Security Policy

## Reporting a vulnerability

Do not publish passwords, secret keys, session tokens, personal information or exploitable vulnerability details in a public issue. Contact the repository owner privately with a clear description, affected route/component and steps to reproduce.

## Secret handling

- Store database credentials, admin credentials and payment secrets in environment variables or the hosting provider's secret manager.
- Keep `.env` and other local secret files out of version control.
- Never include real customer/order information in public screenshots, sample data or issue reports.
- If a secret was committed, rotate it immediately. Removing it from the latest commit does not remove it from Git history.
