# Health Clinic API Automation (REST Assured + Java, Cucumber BDD)

REST Assured / Cucumber-JVM / TestNG framework (Java 17, Maven) for a clinic REST API: doctors,
patient registration and appointment booking, including slot conflicts, cancellation, validation,
not-found and unauthorised paths.

There is no public demo clinic API, so the API contract is implemented as a **WireMock stub** that
ships inside the repository (`src/test/resources/wiremock/mappings`). The stub starts on a random
port at the beginning of the test run and the suite runs against it, which makes the build
self-contained and deterministic on CI. Point `base.url` at a real deployment to run the same
scenarios against it. The stub uses WireMock scenario states for stateful flows (cancelling an
appointment changes what is returned afterwards) and response templating to echo request values.

Scenarios are written in Gherkin under `src/test/resources/features`. Step definitions call a service
class (the API equivalent of a page object) and share a per-scenario `ScenarioContext` through
PicoContainer. Every scenario's HTTP transcript is attached to the Cucumber report.

Matching UI frameworks for the health domain: `health-selenium-java` and `health-playwright-dotnet`.

## Features and scenarios (28)

| Feature (tag) | Scenario |
|---|---|
| doctors-patients (`@doctors @patients`) | All doctors are listed |
| doctors-patients | Doctors can be filtered by specialty |
| doctors-patients | A patient can be fetched by id |
| doctors-patients | An unknown patient returns 404 |
| doctors-patients | A new patient is registered with an id |
| doctors-patients | Registering without a date of birth is rejected |
| doctors-patients | Calls without an API key are rejected |
| appointments (`@appointments`) | Booking a free slot creates the appointment |
| appointments | Booking a taken slot is refused |
| appointments | Booking for an unknown patient fails |
| appointments | An appointment can be fetched by id |
| appointments | Cancelling an appointment changes its status |
| appointments | Cancelling twice is refused |
| appointments | An unknown appointment returns 404 |
| prescriptions (`@prescriptions`) | Prescribing for a booked appointment issues an active prescription valid for 30 days |
| prescriptions | Prescribing for a cancelled appointment is refused |
| prescriptions | Prescribing without a dosage is rejected |
| prescriptions | A patient's prescriptions are listed with their status |
| prescriptions | The last refill uses the prescription up |
| prescriptions | An unknown prescription returns 404 |
| prescriptions | Prescriptions of an unknown patient return 404 |
| lab-orders (`@laborders`) | Ordering tests for a booked appointment creates a lab order |
| lab-orders | Ordering tests for a cancelled appointment is refused |
| lab-orders | Ordering without any test is rejected |
| lab-orders | A completed lab order carries its results with reference ranges |
| lab-orders | Results of an order still being processed are not available yet |
| lab-orders | A patient's lab orders are listed |
| lab-orders | An unknown lab order returns 404 |

Responses are also validated against JSON schemas in `src/test/resources/schemas`.

## Running

Requirements: JDK 17 or newer and Maven 3.9.

```powershell
mvn test
```

Run one feature by tag:

```powershell
mvn test "-Dcucumber.filter.tags=@appointments"
```

| Setting | Property / env var | Default |
|---|---|---|
| Base URL | `-Dbase.url` / `BASE_URL` | `embedded` (start the WireMock stub); any `https://...` targets a deployment |
| API key | `-Dapi.key` / `API_KEY` | `portfolio-demo-key` (what the stub expects in `X-Api-Key`) |
| Timeout | `-Dtimeout.seconds` / `TIMEOUT_SECONDS` | `30` |

Reports: `target/cucumber-reports/cucumber.html` (with the HTTP transcript per scenario) and
`cucumber.json`; TestNG output under `target/surefire-reports`.

## Continuous integration

`.github/workflows/api-tests.yml` runs the suite on every push and pull request to `main` and uploads the reports.

## Layout

```
pom.xml
src/main/java/com/clinic/api/
  config/ConfigReader.java        config.properties + system property / env overrides
  client/ApiClient.java           base request specification (base URL, JSON, API key, log filter)
  client/TrafficLogFilter.java    records requests and responses for the report
  services/ClinicService.java     doctors, patients, appointments
src/test/java/com/clinic/api/bdd/
  hooks/Hooks.java                WireMock lifecycle, state reset, transcript attachment
  steps/                          CommonSteps, ClinicSteps, PrescriptionSteps
  support/ScenarioContext.java    per-scenario state (service, last response, remembered values)
  runners/TestRunner.java         Cucumber + TestNG runner
src/test/resources/
  features/                       doctors-patients, appointments, prescriptions
  schemas/                        patient, appointment, prescription, error
  wiremock/mappings/              the API stub (doctors-patients, appointments, prescriptions, unauthorized)
  config.properties
```
