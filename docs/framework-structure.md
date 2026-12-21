# Framework structure

The project keeps framework support code and API tests under Maven's test source
set because they are only used to execute tests. Shared test infrastructure is
grouped by responsibility under `com.sohail.api`.

```text
src/test/
├── java/com/sohail/api/
│   ├── config/       # Configuration loading (ConfigReader)
│   ├── constants/    # API endpoint constants (EndPoints)
│   ├── core/         # Shared REST Assured setup (BaseTest) & ThreadLocal WebDriver (DriverManager)
│   ├── listeners/    # TestNG lifecycle hooks & failure diagnostics (TestListener)
│   ├── models/       # Typed Jackson POJOs for API requests & responses (LoginSession)
│   ├── reporting/    # Extent report lifecycle and ThreadLocal test context
│   ├── utils/        # Shared API validation/logging (ApiTestHelper) & screenshots (ScreenshotUtils)
│   └── tests/        # API tests organized by domain
│       └── auth/
└── resources/
    └── config.properties
```

Run the configured TestNG suite with `mvn clean test`. The Extent report is
written to `target/AutomationReport.html`, and failure screenshots (when a
`WebDriver` session is active via `DriverManager`) are saved under
`target/screenshots/` and embedded directly inside the report.
