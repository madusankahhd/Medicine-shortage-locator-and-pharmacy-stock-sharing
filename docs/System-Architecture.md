# How a medicine search works

The React interface calls the directory and locator services. The locator combines pharmacy locations with batch quantities through REST requests.

```mermaid
flowchart TD
    UI["React and Vite · 5173"] -->|Login and catalogue| D["Directory · 8081"]
    UI -->|Medicine search| L["Locator · 8084"]
    L -->|Pharmacy list| D
    L -->|Batches by pharmacy| S["Stock · 8083"]
    D --> A[(user_pharmacy_db)]
    L --> B[(shortage_locator_db)]
    S --> C[(pharmacy_stock_db)]
```

The three logical databases share a local MongoDB instance on port 27017. Each service declares its database in its own `src/main/resources/application.properties`. The locator uses `pharmacy.service.url` and `stock.service.url` to reach its dependencies.

## Request path

1. The browser sends a name and optional location filters to `GET /api/locator/search`.
2. `PharmacyClient` requests `GET /api/pharmacies`. The locator filters the directory by city and district.
3. For each matching pharmacy, `StockClient` calls `GET /api/stock/pharmacy/{pharmacyId}`.
4. `LocatorService` groups matching batches by medicine, excludes expired quantities, applies the minimum quantity and ranks the results. The locator records the search.

A search covering five matching pharmacies therefore requires one directory call and five stock calls. This count describes the name-search path only. A search result does not reserve stock.

## Interpreting availability

A quantity of zero gives `OUT_OF_STOCK`. Positive quantities at or below the threshold give `LOW_STOCK`. Larger quantities give `IN_STOCK`. The current implementation takes the maximum threshold across all batches, including expired ones. See the [boundary checks](Testing-Documentation.md) for an example.

The [catalogue API guide](Medicine-Catalogue-API-Documentation.md) covers the medicine endpoints.
