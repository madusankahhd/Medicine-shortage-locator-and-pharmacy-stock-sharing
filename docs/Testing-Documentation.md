# Verification guide

**Member 07 · HI Ahamed** ([isnas25](https://github.com/isnas25)) · QA and technical documentation

This contribution covers the [installation guide](Installation-Guide.md), [architecture notes](System-Architecture.md) and verification procedures below. Documentation and focused checks were prepared with AI assistance. Manual end-to-end verification remains separate.

Run these commands from the [repository root](Installation-Guide.md) to execute the focused service tests with Maven.

```powershell
.\mvnw.cmd -f pharmacy-stock-service/pom.xml "-Dtest=StockServiceTest" test
.\mvnw.cmd -f shortage-locator-service/pom.xml "-Dtest=LocatorServiceTest" test
```

Check the test totals, failures and errors in each module's `target/surefire-reports` folder. Record the revision with `git rev-parse --short HEAD`.

## Evidence from the local review

The Java sources and tests in both service modules matched the reviewed copy after line-ending normalization. A separate Java 17 runner invoked each test with a fresh fixture and setup. All six stock methods and five locator methods passed with mock dependencies. The offline Maven run failed to resolve its parent, so this result does not certify a clean Maven build.

| Area | Observed behaviour |
| --- | --- |
| Stock | Tests covered threshold transitions, zero quantity, expiry alerts, duplicate batches and history updates. |
| Locator | Tests covered search order, city filtering, expired units, status boundaries and missing location input. |
| Browser validation | Submitting an empty medicine name triggered a required-field message. |
| Empty search | Searching for the synthetic name DemoItem2109 in Colombo returned zero results with an empty directory. |

## Additional mock-data checks

| Input | Observed output |
| --- | --- |
| 12 valid units, threshold 10 | 12 units, IN_STOCK |
| Same batch plus 40 expired units with threshold 20 | 12 units, LOW_STOCK |
| 12 units expiring today, threshold 10 | 12 units, IN_STOCK |
| Expired batch alone | 0 units, OUT_OF_STOCK |
| Two pharmacies with 5 and 50 units, minimums 5, 6, 50 and 51 | 2, 1, 1 and 0 matches respectively |

These observations came from a separate temporary harness. They are not additional tests in the repository.

## Integration check still to run

Use a disposable test database. Save a synthetic pharmacy and a valid stock batch of 12 units with threshold 10. Search by the same medicine name and city. Check that a minimum of 12 includes the pharmacy and a minimum of 13 excludes it. Record the HTTP responses and compare them with the UI. Keep credentials and contact details out of screenshots.

The dashboard stock cards contain fixed values in `App.jsx`. Use the actual stock response to verify quantities.

## Locator HTTP behaviour checked on 16 December 2026

These results come from an AI-assisted, temporary Spring MockMvc harness against the locator source at `f303ad1`. The controller, service, validation and exception handler ran in process. The directory and repositories used test doubles. No live MongoDB records were written.

All cases use `GET /api/locator/search` with city `Colombo` and minimum quantity 0 unless indicated. The test fixture supplies one matching pharmacy with 50 units.

| Case | Input or condition | Observed response |
| --- | --- | --- |
| L1 | Name `panadol` | 200, City Pharmacy, 50 units, IN_STOCK |
| L2 | Name `demo2109` | 200, empty JSON array |
| L3 | Name `x` | 400, validation error on medicineName |
| L4 | Name `panadol`, minimum -1 | 400, validation error on minQuantity |
| L5 | Name `panadol`, simulated stock connection failure | 503, JSON error naming the unavailable stock service |

### Reproducing the failure path

1. Use the fixtures from `LocatorServiceTest.setUp()` and keep a matching Colombo pharmacy. Without a match, the locator may never call the stock client.
2. For L5, inject a real `StockClient` with a mocked `RestTemplate` that throws `ResourceAccessException` on the stock fetch. Use a standalone `LocatorController` with `GlobalExceptionHandler`.
3. Check both the response status and the error body. L2 means the search completed without a match. L5 means the search could not establish availability.

The five cases are separate from the existing JUnit suite. The temporary harness ran from emitted classes after a compiler cleanup error. This is not a clean Maven run or proof of a live service outage. For a manual integration check, use an isolated test environment with a matching pharmacy, stop only its stock process, repeat the request, restart stock and verify recovery.
