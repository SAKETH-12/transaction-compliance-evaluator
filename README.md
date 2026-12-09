# Transaction Compliance Evaluator (Java 21)

A small, extensible rule engine that reads customer transactions from JSON and independent rules from CSV, evaluates each rule, and prints breaches in transaction input order and ascending rule ID order.

## Requirements
- JDK 21

## Run
Place the two input files in the project root, then:

```bash
./gradlew clean build
./gradlew run --args="transactions.json rules.csv"
```

On Windows, use `gradlew.bat` instead of `./gradlew`. The Gradle wrapper downloads the configured Gradle version automatically. The application plugin also supports creating a distribution with `./gradlew installDist`.

## Sample Output
Result of `./gradlew run --args="transactions.json rules.csv"` with the supplied sample files:

```text
Transaction    Breached Rules
TXN001    R001 (HIGH), R003 (MEDIUM), R006 (MEDIUM)
TXN002    R002 (HIGH), R005 (LOW), R007 (LOW), R008 (LOW)
TXN003    R005 (LOW)
TXN004    R001 (HIGH), R002 (HIGH), R003 (MEDIUM), R006 (MEDIUM), R007 (LOW)
TXN005    R002 (HIGH), R008 (LOW)
TXN006    R005 (LOW)
TXN007    R001 (HIGH), R004 (CRITICAL), R006 (MEDIUM), R007 (LOW)
TXN008    R001 (HIGH), R002 (HIGH), R003 (MEDIUM), R006 (MEDIUM), R007 (LOW), R008 (LOW)
```

## Tests
```bash
./gradlew test
```
The included tests cover strict numeric boundaries, case-sensitive string operators, `in`, UTC hour conversion, empty breach sets, and reading the supplied sample files.

## Design
- **Ports/adapters (lightweight hexagonal architecture):** `InputReader` handles JSON/CSV boundaries; domain records are immutable; `RuleEvaluator` is the domain engine; `ConsoleReportWriter` is an output adapter.
- **Strategy:** `Operator` plus the evaluator's operator dispatch isolates comparison behavior. New operators can be added centrally.
- **Registry/functional accessor map:** supported transaction fields are mapped to accessors, avoiding reflection and making new fields explicit.
- **Dependency inversion:** `ComplianceService` receives the evaluator and executor rather than constructing infrastructure internally.
- **Concurrency:** a bounded fixed-size executor evaluates transactions concurrently. `invokeAll` preserves submission-order future collection, so report order remains the same as input order. The executor is bounded to at most 8 workers in the CLI. This is CPU-bound work; virtual threads would not improve CPU throughput.
- **Immutability:** Java records and copied lists prevent accidental mutation across worker threads.

## Input validation and failure policy
- JSON file/read/parse errors and missing top-level `transactions` array fail the run.
- Each transaction is validated independently. Missing fields, wrong types, invalid timestamps, negative amounts, and duplicate transaction IDs are reported to stderr and that transaction is skipped. Valid transactions continue.
- Rules are configuration, not individual business events. A malformed rule, unsupported field/operator, invalid severity, duplicate rule ID, or invalid numeric threshold fails the run. Continuing with a partial ruleset could silently produce false-negative compliance output.
- Numeric values use `BigDecimal` (not floating point); `gt`/`lt` are strict. String comparisons are case-sensitive. `timestamp.hour` is converted to UTC as required by the brief.
- `in` values are split on commas and trimmed. CSV quoting is delegated to Apache Commons CSV, so quoted comma-separated values are handled.
- Output is deterministic: transactions preserve input order; breaches sort by rule ID.

## Extension points
- Add a field in `RuleEvaluator`'s accessor registry and `InputReader.validateField`.
- Add an operator in `Operator` and its matching branch in `RuleEvaluator`.
- Add an output adapter (JSON, database, API) without changing domain evaluation.
- For very large files, replace in-memory loading with streaming/batched ingestion, bounded work queues, metrics, and a dead-letter/quarantine file for rejected transactions.

## Assumptions / deliberate scope
- Unknown transaction fields are ignored; all required fields in the brief are mandatory.
- Amounts cannot be negative.
- Duplicate transaction IDs are rejected after the first occurrence.
- Rule IDs are sorted lexicographically, matching ascending rule ID order (e.g. R2 precedes R10 lexically; if numeric ordering is required, define that explicitly).
- The brief does not define a maximum file size or a persistence/retry contract, so this solution loads both inputs in memory and does not retry deterministic parse/validation failures.

## Tools and time
- Implementation generated with assistance from ChatGPT; review and run tests before submission.
- Time spent: fill in your actual elapsed time before submitting; do not claim an inaccurate duration.
