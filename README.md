# ShopSmart API Test Automation Framework

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![REST Assured](https://img.shields.io/badge/REST%20Assured-5.5.6-2E7D32)
![TestNG](https://img.shields.io/badge/TestNG-7.11.0-FF6F00)
![Maven](https://img.shields.io/badge/Maven%20Surefire-3.2.5-C71A36?logo=apachemaven&logoColor=white)
![Postman](https://img.shields.io/badge/Postman%20%2F%20Newman-API%20Collections-FF6C37?logo=postman&logoColor=white)
![ExtentReports](https://img.shields.io/badge/ExtentReports-5.1.2-1565C0)
![Jenkins](https://img.shields.io/badge/Jenkins-Declarative%20CI%2FCD-D24939?logo=jenkins&logoColor=white)

A modular, enterprise-pattern API test automation framework demonstrating end-to-end CRUD workflow validation, centralized response and SLA assertions, self-contained failure diagnostics, and audience-targeted Jenkins CI/CD reporting.

> **Test Target & Release Readiness Note:** Tests run against a MockAPI.io-hosted `LoginSession` resource simulating authentication-session CRUD workflows. Passing automation validates functional API behavior and framework reliability; it does not independently establish production release readiness.

---

## Live Verification & Execution Snapshot

**Last Verified Run:** December 22, 2026 | **REST Assured / TestNG:** 9/9 Passed (100%) | **Postman / Newman:** 7 Requests · 34/34 Assertions Passed

| Artifact | What It Demonstrates | Access |
|---|---|---|
| 💻 **Source Repository** | Full Java 21 framework, `Jenkinsfile`, and Maven configuration | [View on GitHub](https://github.com/sohailakrams/RestAssured-Automation) |
| 📋 **Executive Quality Summary** | Quality assessment, test coverage, limitations, risks, and QA recommendations |<a href="reports/execution-summary/ExecutiveSummary.md"> View Executive Summary </a>|
| 📊 **REST Assured Extent Report** | Offline dark-theme HTML report with embedded request/response diagnostics | [View Live Report](https://sohailakrams.github.io/RestAssured-Automation/reports/restassured/AutomationReport.html) |
| 📊 **Newman HTML Report** | Postman collection run (7 API requests, 34 assertions, 0 failures) | [View Live Report](https://sohailakrams.github.io/RestAssured-Automation/reports/newman/ShopSmart-PROD.html) |
| 📊 **TestNG Report** | Native TestNG suite execution output | [View Live Report](https://sohailakrams.github.io/RestAssured-Automation/reports/testng/TestNG-Report.html) |
| 🎥 **Portfolio Walkthrough** | End-to-end demo covering Postman, REST Assured, Extent Reports, and Jenkins *(optional)* | [Watch Demo](<!-- replace with walkthrough video URL, or remove row if unpublished -->) |

> *Tip: Use **Ctrl + Click** (Windows) or **right-click → Open link in new tab** to keep this overview open while inspecting live reports.*

---

## Architecture & Key Engineering Decisions

The framework enforces clean separation across configuration, endpoint constants, typed Jackson POJOs, execution listeners, reporting, and test suites so coverage scales with minimal maintenance.

```mermaid
flowchart LR
    A["Jenkins Declarative Pipeline"] --> B["Maven Surefire / TestNG"]
    B --> C["ConfigReader<br/>config.properties + -D overrides"]
    B --> D["REST Assured Suites<br/>BaseTest + Typed POJOs"]
    D --> E["MockAPI.io<br/>LoginSession API"]
    D --> F["TestListener<br/>ISuiteListener + ITestListener"]
    F --> G["Extent Spark HTML Report<br/>Request/Response Evidence"]
    A --> H["Artifact Archiving<br/>Role-Based Email Alerts"]
```

* **Dual-Layer API Strategy (Postman/Newman + REST Assured):** Postman and Newman provide rapid exploratory validation and lightweight collection checks (7 requests / 34 assertions), while Java 21 + REST Assured provides strongly typed Jackson POJO serialization, reusable `RequestSpecification` setup, and CI-grade extensibility.
* **Zero-Edit Environment Switching:** `ConfigReader` loads defaults from `config.properties` and accepts Maven `-D` CLI overrides (`baseUrl`, `environment`, `timeout`, `maxResponseTime`) for multi-environment CI execution without modifying tracked files.
* **Self-Contained Failure Diagnostics:** On any failed test, `TestListener` invokes `ApiTestHelper.attachFailureApiEvidence(...)` to attach formatted Request JSON and Response Body code blocks directly inside `target/AutomationReport.html`—eliminating manual log hunting during triage.
* **Intentional Hybrid-Ready Screenshot Hook:** `DriverManager` (`ThreadLocal`) and `ScreenshotUtils` (Selenium 4.29.0) are wired so the reporting core can be reused unchanged for hybrid UI + API suites. Pure API tests skip screenshot capture cleanly with zero browser startup overhead.
* **Self-Tested Framework Utilities:** Core utility logic (`ScreenshotUtils`) carries dedicated unit tests to verify framework reliability independently of live API endpoints.

See [docs/framework-structure.md](docs/framework-structure.md) and [docs/api-scenarios.md](docs/api-scenarios.md) for detailed component design and scenario specifications.
---

## Visual Preview

<!-- Add 2 crisp screenshots under docs/images/ uncomment the lines below -->

| Extent Spark Executive Dashboard | Automated Failure Request/Response Evidence |
|---|---|
| ![Extent Report Dashboard](docs/images/extent-dashboard.png) | ![API Failure Evidence](docs/images/api-failure-evidence.png) |


*Live interactive HTML reports are linked in the **Live Verification & Execution Snapshot** table above.*

---

## Verified Test Coverage

| Layer / Suite | Executed Scope | Key Validations |
|---|---|---|
| **REST Assured — CRUD Workflow** (`LoginSessionCrudFlowTest`) | End-to-end Create → Read → Update → Delete session lifecycle | HTTP status codes, typed Jackson POJO deserialization, state consistency across chained requests |
| **REST Assured — Endpoint & Negative Tests** (`LoginSessionApiTest`) | Targeted endpoint checks and invalid/non-existent resource handling | Expected success and error codes, JSON payload integrity, response-time SLA checks (`maxResponseTime`) |
| **Framework Utility Unit Tests** (`utils`) | Isolated verification of internal framework helpers | Safe screenshot handling and failure-evidence utility behavior |
| **Postman / Newman Collection** | 7 API requests · 34 assertions | Independent collection-level functional and response validations |

*Total TestNG Suite: 9 tests executed (<!-- update with exact split, e.g., 7 API tests + 2 utility unit tests -->).*

---

## Tech Stack

| Layer | Technology | Version | Role |
|---|---|---|---|
| **Language & Build** | Java (`maven.compiler.release=21`) & Maven Surefire | 21 / 3.2.5 | Compilation, dependency management, and suite execution |
| **API Automation (Code)** | REST Assured | 5.5.6 | Fluent HTTP client and response/SLA assertions |
| **API Automation (Collections)** | Postman / Newman | — | Collection-based validation and CLI HTML reporting |
| **Serialization** | Jackson Databind | 2.20.1 | Strongly typed JSON-to-POJO mapping (`LoginSession`) |
| **Test Runner** | TestNG | 7.11.0 | Suite orchestration (`testng.xml`) and lifecycle listeners |
| **Reporting** | ExtentReports (`ExtentSparkReporter`) | 5.1.2 | Offline dark-theme HTML reports with embedded diagnostics |
| **Hybrid Failure Hook** | Selenium `TakesScreenshot` | 4.29.0 | Optional Base64 screenshot capture when `WebDriver` is active |
| **CI/CD** | Jenkins Declarative Pipeline (`Jenkinsfile`) | — | Automated execution, report publishing, and targeted alerts |

---

## Project Structure

```text
RestAssured-Automation/
├── Jenkinsfile                     # Declarative CI/CD pipeline & role-based email alerts
├── pom.xml                         # Maven dependencies & Java 21 / Surefire config
├── testng.xml                      # TestNG suite definition
├── postman/                        # Postman collections & environments (adjust path if stored elsewhere)
├── docs/
│   ├── framework-structure.md      # Detailed architecture documentation
│   └── api-scenarios.md            # API test scenario matrix
└── src/test/
    ├── java/com/sohail/api/
    │   ├── config/                 # ConfigReader (config.properties + -D overrides)
    │   ├── constants/              # EndPoints constants
    │   ├── core/                   # BaseTest (RequestSpecification) & DriverManager (ThreadLocal)
    │   ├── listeners/              # TestListener (ISuiteListener + ITestListener)
    │   ├── models/                 # Typed Jackson POJOs (LoginSession)
    │   ├── reporting/              # ExtentManager & ExtentTestManager
    │   ├── utils/                  # ApiTestHelper & ScreenshotUtils (+ unit tests)
    │   └── tests/auth/             # LoginSessionApiTest & LoginSessionCrudFlowTest
    └── resources/
        └── config.properties       # Default environment & SLA configuration
```

---

## Quick Start & Test Execution

### Prerequisites
* **Java 21** (JDK) and **Maven 3.9+**
* *(Optional for Postman runs)* **Node.js** and **Newman CLI** (`npm install -g newman`)

### Run REST Assured Suite (Maven / TestNG)
```bash
# Run full configured TestNG suite (testng.xml)
mvn clean test

# Override environment & SLA settings at runtime without editing config.properties
mvn clean test \
  -DbaseUrl=[https://your-env.example.com/api/v1](https://your-env.example.com/api/v1) \
  -Denvironment=Staging \
  -Dtimeout=30 \
  -DmaxResponseTime=10

# Run a single test class
mvn test -Dtest=LoginSessionCrudFlowTest
```

### Run Postman Collection (Newman CLI)
```bash
# Replace placeholders with your actual collection and environment file paths
newman run postman/<collection-file>.json -e postman/<environment-file>.json
```

---

## Reporting & Failure Diagnostics

* **Offline HTML Report:** Generated at `target/AutomationReport.html` using `ExtentSparkReporter` (dark theme, offline mode enabled so reports render reliably without CDN access).
* **Automatic API Failure Evidence:** On test failure, `TestListener` automatically embeds formatted Request JSON and Response Body code blocks via `ApiTestHelper.attachFailureApiEvidence(...)`.
* **Hybrid Browser Screenshots:** When a `WebDriver` is bound through `DriverManager.setDriver(driver)`, `ScreenshotUtils` saves timestamped `.png` files under `target/screenshots/` and embeds Base64 images directly into `target/AutomationReport.html`. Pure API runs skip this hook cleanly.

---

## CI/CD Pipeline (Jenkins)

The declarative [Jenkinsfile](Jenkinsfile) automates execution, historical traceability, and stakeholder communication:

| Pipeline Stage / Action | Responsibility |
|---|---|
| **Build & Test Execution** | Executes `mvn clean test` with configured environment parameters |
| **HTML Report Publishing** | Publishes offline `target/AutomationReport.html` directly inside the Jenkins build view |
| **Artifact Archiving** | Archives Extent HTML reports and Maven Surefire XML results for build-over-build auditability |
| **Audience-Targeted Notifications** | Routes HTML summary emails by build outcome: `SUCCESS` → Stakeholders & QA Managers; `UNSTABLE` / `FAILURE` → Developers for immediate triage |

---

## Enterprise Scope & Production Readiness Roadmap

Because this repository targets a public MockAPI.io sandbox, the following production controls are intentionally out of scope here and are typically layered in for enterprise client engagements:

* **Authentication & Secrets Governance:** OAuth2/JWT token lifecycle management with Jenkins Credentials or Vault injection.
* **Contract Governance:** JSON Schema / OpenAPI contract validation to catch breaking schema drift early in CI.
* **Scale & Isolation:** Parallel TestNG execution benchmarks, isolated test-data seeding, and containerized CI agents (Docker).

---

## About the Author

**Sohail Akram** — Senior QA Analyst & Test Automation Consultant with **15+ years of experience** in enterprise QA strategy, test architecture, UI/API automation frameworks, quality transformation, and Agile CI/CD delivery.

* **Core Expertise:** Test Architecture · REST Assured & Postman/Newman · Selenium & Playwright · TestNG & Maven · Jenkins CI/CD · QA Leadership
* **Connect:** [LinkedIn](https://www.linkedin.com/in/sohail-akram-85100756/) · [GitHub](https://github.com/sohailakrams) · [Portfolio Walkthrough](<!-- optional video link -->)
