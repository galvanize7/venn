# Velocity Limiter

A Java 21 and Spring Boot 4.2.0 command-line application that evaluates JSON fund-load attempts against per-customer idempotency and velocity limits backed by an in-memory H2 relational database.

## Table of Contents
- [Business Rules](#business-rules)
- [Architecture & Design](#architecture--design)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Setup & Environment Configuration](#setup--environment-configuration)
- [Running the Application](#running-the-application)
- [Input & Output Format](#input--output-format)
- [Running Tests](#running-tests)
- [Configuration Properties](#configuration-properties)
- [Troubleshooting](#troubleshooting)

## Business Rules

Each incoming load attempt is evaluated in order against the following rules (all time boundaries calculated in **UTC**):

1. **Idempotency:** Duplicate `(customer_id, id)` load attempts are ignored and produce **no output line**.
2. **Daily Amount Limit:** Maximum **$5,000.00** accepted per customer per UTC calendar day.
3. **Weekly Amount Limit:** Maximum **$20,000.00** accepted per customer per Monday–Sunday UTC week.
4. **Daily Load Count:** Maximum **3** accepted loads per customer per UTC calendar day.
5. **Declined Attempts:** Declined attempts are persisted with `accepted = false` (enforcing idempotency for retries) and **do not** count toward daily or weekly velocity limits.

## Architecture & Design

- **`FileProcessorRunner` (`CommandLineRunner`):** Streams NDJSON input line-by-line via `BufferedReader` and writes JSON responses to `output.txt` and `stdout`. Isolates malformed JSON or invalid amounts with per-line error handling and structured SLF4J logging without halting batch processing.
- **`VelocityLimitService`:** Coordinates idempotency lookup, UTC day and ISO Monday–Sunday week window calculation, rule evaluation, and transactional persistence.
- **Strategy-Based Rules (`VelocityRule`):** Encapsulates business limits in modular Spring components (`DailyAmountRule`, `WeeklyAmountRule`, `DailyCountRule`) referencing shared thresholds in `VelocityLimits`.
- **Persistence (H2 + Spring Data JPA):** Uses `src/main/resources/schema.sql` to initialize the `funds` table with composite primary key `(customer_id, load_id)` and an index on `(customer_id, week_start_date, accepted)`, validated at startup via `ddl-auto: validate`.

## Prerequisites

- **Java 21+** (`JAVA_HOME` pointing to a Java 21 JDK)
- **Maven Wrapper** (`.\mvnw.cmd` on Windows PowerShell, `./mvnw` on macOS/Linux)

## Setup & Environment Configuration

Verify that your terminal is using Java 21 before running Maven commands:

### Windows (PowerShell)
```powershell
java -version
echo $env:JAVA_HOME
```

If `JAVA_HOME` points to an older JDK version, set it to your Java 21 installation for the current session:
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

### macOS / Linux (Bash/Zsh)
```bash
java -version
echo $JAVA_HOME
```

## Running the Application

### 1. Run with Default Input and Output
Reads from `src/main/resources/input.txt` (`classpath:input.txt`) and writes results to `output.txt` and `stdout`:

**Windows (PowerShell):**
```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
./mvnw spring-boot:run
```

### 2. Run with Custom Input and Output File Paths
Override `app.input-file` and `app.output-file` via command-line arguments:

**Windows (PowerShell):**
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--app.input-file=file:input.txt --app.output-file=output.txt"
```

**macOS / Linux:**
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--app.input-file=file:input.txt --app.output-file=output.txt"
```

### 3. Build and Run Executable JAR

**Windows (PowerShell):**
```powershell
.\mvnw.cmd clean package -DskipTests
java -jar target\home-task-0.0.1-SNAPSHOT.jar
```

**macOS / Linux:**
```bash
./mvnw clean package -DskipTests
java -jar target/home-task-0.0.1-SNAPSHOT.jar
```

To pass custom file paths to the packaged JAR:
```bash
java -jar target/home-task-0.0.1-SNAPSHOT.jar --app.input-file=file:input.txt --app.output-file=output.txt
```

## Input & Output Format

### Input (`input.txt` — NDJSON)
One JSON object per line:
```json
{"id":"15887","customer_id":"528","load_amount":"$3318.47","time":"2000-01-01T00:00:00Z"}
{"id":"15887","customer_id":"528","load_amount":"$3318.47","time":"2000-01-01T00:01:00Z"}
{"id":"30081","customer_id":"154","load_amount":"$1413.18","time":"2000-01-01T01:01:22Z"}
```

### Output (`output.txt` & `stdout` — NDJSON)
One JSON decision per unique `(customer_id, id)` attempt (duplicates omitted):
```json
{"id":"15887","customer_id":"528","accepted":true}
{"id":"30081","customer_id":"154","accepted":true}
```

## Running Tests

### 1. Run All Tests (Unit + Integration)

**Windows (PowerShell):**
```powershell
.\mvnw.cmd clean test
```

**macOS / Linux:**
```bash
./mvnw clean test
```

### 2. Run Only Unit Tests
Executes fast, isolated JUnit 5 tests in `ca.venn.hometask.unit.*` without starting Spring or H2:

**Windows (PowerShell):**
```powershell
.\mvnw.cmd test "-Dtest=ca.venn.hometask.unit.**.*Test"
```

**macOS / Linux:**
```bash
./mvnw test -Dtest=ca.venn.hometask.unit.**.*Test
```

### 3. Run Only Integration Tests
Executes end-to-end Spring Boot + H2 tests in `ca.venn.hometask.integration.*`:

**Windows (PowerShell):**
```powershell
.\mvnw.cmd test "-Dtest=ca.venn.hometask.integration.**.*IntegrationTest"
```

**macOS / Linux:**
```bash
./mvnw test -Dtest=ca.venn.hometask.integration.**.*IntegrationTest
```

### 4. Run a Single Test Class

**Windows (PowerShell):**
```powershell
.\mvnw.cmd test "-Dtest=VelocityIntegrationTest"
.\mvnw.cmd test "-Dtest=WeeklyAmountRuleTest"
```

**macOS / Linux:**
```bash
./mvnw test -Dtest=VelocityIntegrationTest
./mvnw test -Dtest=WeeklyAmountRuleTest
```

## Future Improvements & Production Considerations

- **Concurrency & Atomic Locking:** Add `@Transactional` boundaries and customer/week-level locking or unique constraint conflict handling so concurrent load attempts for the same customer cannot race.
- **Input & Timestamp Edge Cases:** Skip blank/whitespace lines cleanly in `FileProcessorRunner`, validate malformed JSON/amount payloads explicitly, and derive UTC day and Monday–Sunday week windows strictly from each event's `time` field for out-of-order historical records.
- **Additional Test Scenarios:** Expand integration coverage for Sunday `23:59:59Z` to Monday `00:00:00Z` UTC week rollovers, duplicate retries of previously declined loads, and malformed NDJSON line resilience.
- **Observability & Metrics:** Add structured counters for accepted, declined, duplicate, and malformed records alongside logs to simplify production troubleshooting.

## Troubleshooting

- **Maven TLS `handshake_failure` when downloading dependencies:** Verify `JAVA_HOME` points to Java 21 (`java -version`), ensure no VPN/proxy is intercepting HTTPS to `repo.maven.apache.org`, or run `.\mvnw.cmd -o ...` once dependencies are cached locally.
- **`SchemaManagementException: missing table [funds]`:** Confirm `src/main/resources/schema.sql` exists and `spring.sql.init.mode: always` is active in `application.yml`.
- **Mockito dynamic agent warning on Java 21 during tests:** Informational JVM warning emitted when ByteBuddy self-attaches during Spring Boot test startup; it does not affect test results.