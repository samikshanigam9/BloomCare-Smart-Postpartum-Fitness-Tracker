# BloomCare verification plan

## Existing automated tests
RecoveryScoreCalculatorTest contains three JUnit methods: strong inputs (100), moderate inputs (65), and status boundaries (80, 60, 59). Run from the configured Android project root:

```bash
./gradlew testDebugUnitTest
```

Record the actual Gradle result and HTML report path (typically app/build/reports/tests/testDebugUnitTest/index.html). Existing test code was inspected; execution has not been verified in this review.

## Manual acceptance checks
Use a dedicated demo Firebase project and synthetic data only.

| ID | Action | Expected outcome | Status |
| --- | --- | --- | --- |
| M01 | Create demo account and sign in | Dashboard opens | Not run |
| M02 | Add water, reopen app | Count persists and history appears | Not run |
| M03 | Save weight and workout | Dashboard and history reflect entries | Not run |
| M04 | Save 6.5 hours sleep, energy 5, mood okay, mild pain | Recovery score 65 | Not run |
| M05 | Enter sleep outside 0–24 hours | Validation error | Not run |
| M06 | Generate AI insight | General wellness guidance or graceful error | Not run |
| M07 | Sign in as a different demo user | Previous account data not displayed | Not run |
| M08 | Attempt cross-UID reads/writes with rules emulator | Access denied | Not run |
| M09 | Disconnect network and attempt a save | No misleading success; recovery behavior recorded | Not run |
| M10 | Rapid or concurrent hydration increments | No lost updates (known risk; verify) | Not run |

## Benchmark reproduction plan
The prior 120-record measurement is documented in BENCHMARK.md; its temporary execution code was removed. Reimplement a debug-only benchmark against an isolated test account, using deterministic synthetic records and a separate benchmark path. Measure acknowledged write completion and server-backed reads using a monotonic timer. Verify count and values. Record device, SDK, database region, network and cache conditions. Perform multiple runs and report median and range, distinguishing cold and warm reads. Remove synthetic data afterwards. Do not claim new measurements until executed.

## Evidence capture
Store sanitized screenshots, test output and demo video links. Never publish personal health data, credentials, debug tokens, or real account identifiers.
