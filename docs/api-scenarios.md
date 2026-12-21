# API Test Scenarios

All API scenarios target the configured `baseUrl` (`src/test/resources/config.properties`) and assert HTTP status codes, `Content-Type` headers, and response SLA latency (`<= maxResponseTime` seconds) via `ApiTestHelper.validateCommonResponse`.

## 1. Login Session Read Suite (`LoginSessionApiTest`)

| # | Test Method | Method & Endpoint | Expected Status | Key Validations |
| :--- | :--- | :--- | :--- | :--- |
| 1 | `getAllLoginSessions` | `GET /login` | `200 OK` | JSON array non-null/non-empty; deserializes into `List<LoginSession>`; first item `id` non-blank and `email` contains `@` |

## 2. Login Session End-to-End CRUD Lifecycle (`LoginSessionCrudFlowTest`)

Tests execute sequentially via `dependsOnMethods` with UUID-generated test emails and an `@AfterClass(alwaysRun = true)` safety cleanup hook.

| Step | Test Method | Method & Endpoint | Expected Status | Key Validations |
| :--- | :--- | :--- | :--- | :--- |
| 1 | `createLoginSession` | `POST /login` | `201 Created` | Serializes `LoginSession` payload; verifies returned `id` is non-blank and `name`/`email` echo input |
| 2 | `getCreatedLoginSession` | `GET /login/{id}` | `200 OK` | Retrieves created record and asserts persisted `id` and `email` match Step 1 |
| 3 | `updateLoginSession` | `PUT /login/{id}` | `200 OK` | Sends updated `LoginSession` POJO; asserts `id` unchanged and `name`/`email` updated |
| 4 | `deleteLoginSession` | `DELETE /login/{id}` | `200 OK` | Deletes the created session and marks cleanup flag complete |
| 5 | `verifyDeletedLoginSessionReturns404` | `GET /login/{id}` | `404 Not Found` | Negative check confirming deleted resource is no longer retrievable |
