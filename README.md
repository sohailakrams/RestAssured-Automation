# RestAssured API Automation Framework

A modular **Java 21 + Maven + TestNG + REST Assured** test automation framework featuring typed Jackson POJO models, centralized response/SLA validation, offline-ready **Extent Spark HTML Reports**, thread-safe failure screenshot support, and a **Jenkins CI/CD** pipeline.

---

## Tech Stack

| Layer | Technology | Version |
| :--- | :--- | :--- |
| Language & Build | Java (`maven.compiler.release=21`) & Maven Surefire | 21 / 3.2.5 |
| API Client | REST Assured | 5.5.6 |
| Serialization | Jackson Databind | 2.20.1 |
| Test Runner | TestNG | 7.11.0 |
| Reporting | ExtentReports (`ExtentSparkReporter`) | 5.1.2 |
| Failure Screenshots | Selenium `TakesScreenshot` (when `WebDriver` is active) | 4.29.0 |
| CI/CD | Jenkins Declarative Pipeline (`Jenkinsfile`) | — |

---

## Project Structure

```text
src/test/
├── java/com/sohail/api/
│   ├── config/       # ConfigReader (config.properties + -D overrides)
│   ├── constants/    # EndPoints constants
│   ├── core/         # BaseTest (RequestSpecification) & DriverManager (ThreadLocal)
│   ├── listeners/    # TestListener (ISuiteListener + ITestListener)
│   ├── models/       # Typed Jackson POJOs (LoginSession)
│   ├── reporting/    # ExtentManager & ExtentTestManager
│   ├── utils/        # ApiTestHelper & ScreenshotUtils (+ unit tests)
│   └── tests/auth/   # API test suites (LoginSessionApiTest, LoginSessionCrudFlowTest)
└── resources/
    └── config.properties
```

See [docs/framework-structure.md](docs/framework-structure.md) and [docs/api-scenarios.md](docs/api-scenarios.md) for detailed design and scenario coverage.

---

## Running Tests

Run the full configured TestNG suite ([testng.xml](testng.xml)):

```bash
mvn clean test
```

Override environment settings at runtime without modifying `config.properties`:

```bash
mvn clean test -DbaseUrl=https://your-env.example.com/api/v1 -Denvironment=Staging -Dtimeout=30 -DmaxResponseTime=10
```

---

## Reporting & Failure Diagnostics

- **HTML Report**: Generated at `target/AutomationReport.html` (dark theme, offline mode enabled).
- **API Failure Evidence**: On any failed test, `TestListener` automatically attaches formatted Request JSON and Response Body code blocks via `ApiTestHelper.attachFailureApiEvidence(...)`.
- **Browser Failure Screenshots**: When a `WebDriver` is bound via `DriverManager.setDriver(driver)`, `ScreenshotUtils` saves timestamped `.png` files under `target/screenshots/` and embeds Base64 images into `target/AutomationReport.html` (pure API tests skip cleanly).

---

## CI/CD Pipeline

[Jenkinsfile](Jenkinsfile) executes `mvn clean test`, publishes `target/AutomationReport.html`, archives report and Surefire XML artifacts, and sends audience-targeted HTML email notifications (`success` → stakeholders/managers; `unstable`/`failure` → developers).
