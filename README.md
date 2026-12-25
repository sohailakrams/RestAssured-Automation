# ShopSmart API Test Automation Framework

Java | REST Assured | TestNG | Maven | Postman/Newman | Extent Reports | Jenkins CI/CD

ShopSmart is an API test automation portfolio project demonstrating
functional API validation, CRUD workflow testing, automated execution,
reporting, and CI/CD integration using REST Assured, TestNG,
Postman/Newman, Extent Reports, and Jenkins.

**Test Environment:** MockAPI.io-hosted LoginSession resource
used to simulate authentication-session CRUD operations.

### Quick Access
- 🌐 https://sohailakrams.github.io/RestAssured-Automation/
- 📊 | REST Assured Extent Report | Detailed API automation evidence | [View Live Report](https://sohailakrams.github.io/RestAssured-Automation/reports/restassured/AutomationReport.html) |
- 📊 | Newman Report | Postman collection execution evidence | [View Live Report](https://sohailakrams.github.io/RestAssured-Automation/reports/newman/ShopSmart-PROD.html) |
- 📊 | TestNG Report | Java test execution results | [View Live Report](https://sohailakrams.github.io/RestAssured-Automation/reports/testng/TestNG-Report.html) |
> [!TIP]
> **Opening Reports:** To keep this README open, use **Ctrl + Click** (Windows) or **right-click → Open link in new tab**.

  
## Framework Architecture

The framework follows a modular structure to separate
test scenarios, reusable components, reporting, and
execution configurations.

- **Tests:** API test scenarios and validations
- **Models:** Request and response data structures
- **Utils:** Reusable API helpers and utilities
- **Listeners:** TestNG execution event handling
- **Reporting:** Extent Reports integration
- **Postman:** Collection-based API testing
- **Jenkins:** Automated execution and CI/CD
### Latest Documented Execution

**Execution Date:** December 22, 2026

**REST Assured / TestNG**
- Tests Executed: 9
- Passed: 9
- Failed: 0
- Pass Rate: 100%

**Postman / Newman**
- API Requests Executed: 7
- Assertions Executed: 34
- Failed Assertions: 0

### Live Reporting Dashboard

| Report | Purpose | Access |
|--------|---------|--------|
| Executive Summary | Quality assessment and test results | <a href="reports/execution-summary/ExecutiveSummary.md"> View Executive Summary </a> |
| REST Assured Extent Report | Detailed API automation evidence | [View Live Report](https://sohailakrams.github.io/RestAssured-Automation/reports/restassured/AutomationReport.html) |
| Newman Report | Postman collection execution evidence | [View Live Report](https://sohailakrams.github.io/RestAssured-Automation/reports/newman/ShopSmart-PROD.html) |
| TestNG Report | Java test execution results | [View Live Report](https://sohailakrams.github.io/RestAssured-Automation/reports/testng/TestNG-Report.html) |

> [!TIP]
> **Opening Reports:** To keep this README open, use **Ctrl + Click** (Windows) or **right-click → Open link in new tab**.

### Quality Assessment

Quality Assessment: All nine documented REST Assured tests passed, covering authentication-session CRUD workflows and framework utility tests. Detailed test coverage, limitations, risks, and QA recommendations are available in the Executive Summary.

Note: Successful automation execution does not independently establish production release readiness.

## Framework Architecture & Capabilities
 
A modular **Java 21 + Maven + TestNG + REST Assured**  test automation framework featuring typed Jackson POJO models, centralized response/SLA validation, offline-ready **Extent Spark HTML Reports**, thread-safe failure screenshot support, and a **Jenkins CI/CD** pipeline.

## Test Coverage Summary

The automation framework demonstrates functional API
testing, CRUD workflow validation, response assertions,
and repeatable test execution.

| Test Category | Coverage |
|---|---|
| Positive API Testing | Valid requests and successful responses |
| Negative API Testing | Invalid inputs and error responses |
| CRUD Operations | Create, Read, Update, Delete |
| HTTP Status Validation | Expected success and error codes |
| Response Validation | JSON structure and field assertions |
| Regression Testing | Repeatable automated test execution |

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

### Project Structure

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

### Running Tests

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
