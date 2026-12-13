# Contributing

Thanks for your interest in improving Gavai Swad.

## Before proposing a change

1. Confirm that you have permission to modify and share the relevant project code and assets.
2. Open an issue describing the bug or proposed improvement.
3. Keep changes focused and avoid committing credentials, private customer data or production database exports.

## Development checks

- Use JDK 21 and the Maven Wrapper.
- Run the application locally with environment variables configured.
- Run the available test suite before opening a pull request:

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

- Manually verify the affected customer or admin workflow.
- Update the README or documentation when behaviour, configuration or setup steps change.

## Pull requests

Include a concise description, the reason for the change, testing performed and screenshots for user-interface updates. Never include secret values in screenshots or logs.
