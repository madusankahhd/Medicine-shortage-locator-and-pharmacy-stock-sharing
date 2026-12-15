# Verification guide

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
