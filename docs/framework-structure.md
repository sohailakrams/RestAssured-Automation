# Framework structure

The project keeps framework support code and API tests under Maven's test source
set because they are only used to execute tests. Shared test infrastructure is
grouped by responsibility under `com.sohail.api`.

```text
src/test/
├── java/com/sohail/api/
│   ├── config/       # Configuration loading
│   ├── constants/    # API endpoint constants
│   ├── core/         # Shared test setup
│   ├── listeners/    # TestNG lifecycle hooks
│   ├── reporting/    # Extent report lifecycle and test context
│   └── tests/        # API tests organized by domain
│       ├── auth/
│       └── users/
└── resources/
    └── config.properties
```

Run the configured TestNG suite with `mvn clean test`. The Extent report is
written to `target/AutomationReport.html`, alongside Maven's other generated
build output.
