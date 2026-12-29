# Admin Service

The Admin service currently exposes a dashboard aggregation endpoint. It combines manager profile data from the User service with travel and income metrics from the Travel service. It does not persist data of its own.

## Features

- Count the managers returned by the User service and count managers whose status is `ACTIVE`.
- Fetch global travel counts, upcoming departures, total income, and monthly income from the Travel service.
- Fetch per-manager travel counts and income, join those metrics to manager profiles, and return up to 10 managers ordered by income descending.

The active-manager count currently compares status strings with `==`, so it may not correctly count all `ACTIVE` managers. A missing per-manager metrics record is represented with zero travels and zero income. Failures from either downstream service are not handled by this service and prevent the dashboard request from succeeding.

## API

| Method | Path | Request | Successful response |
| --- | --- | --- | --- |
| `GET` | `/api/admin/dashboard` | — | `200 OK`, `DashboardResponse` |

No authentication or authorization annotation is applied to this controller endpoint.

### Response DTOs

`DashboardResponse` is the dashboard payload. JSON property names currently follow the Java record component names, including their capitalization and spelling:

```json
{
  "TotalManagers": 12,
  "ActiveManagers": 8,
  "OrganaziedTravels": 34,
  "UpcommingTravels": 5,
  "TotalIncome": 12800.50,
  "monthlyIncoms": [
    { "year": 2026, "month": 12, "income": 2300.00 }
  ],
  "topManagers": [
    {
      "id": "a1b2c3d4-e5f6-47a8-9012-1234567890ab",
      "firstName": "Alex",
      "lastName": "Morgan",
      "avatarUrl": "https://example.test/avatar.png",
      "status": "ACTIVE",
      "organizedTravels": 7,
      "totalIncome": 4100.00
    }
  ]
}
```

`ManagersData` (each item in `topManagers`) contains `id`, `firstName`, `lastName`, `avatarUrl`, `status`, `organizedTravels`, and `totalIncome`.

The Travel Feign client declares these response records:

- `GlobalTravelsData`: `NumberOfOrginizedTravels` (`Integer`), `TotalIncome` (`BigDecimal`), `UpcomingDeparturs` (`Integer`), and `monthlyIncoms` (a list of `MonthlyIncoms`).
- `MonthlyIncoms`: `year`, `month`, and `income`.
- `ManagersTravelData`: `managerId`, `ManagerTravels`, and `ManagerIncome`.

The User Feign client declares `Managers`: `id`, `firstName`, `lastName`, `avatarUrl`, and `status`.

The capitalized and misspelled record component names above are the current implementation's names; align downstream JSON property names to them or normalize the records and contract together.

## Downstream services: required work

The following APIs are called by this service, but they are not currently implemented in the corresponding service. Implement them (or update these Feign contracts and service logic to match actual APIs) before the admin dashboard can work end to end.

### User service

Implement `GET /api/users/managers`, returning a JSON array with one object per manager:

```json
[
  {
    "id": "a1b2c3d4-e5f6-47a8-9012-1234567890ab",
    "firstName": "Alex",
    "lastName": "Morgan",
    "avatarUrl": "https://example.test/avatar.png",
    "status": "ACTIVE"
  }
]
```

This route is required by `UserClient.getAllManagers()`. The User controller currently has commented-out manager dashboard code, but no active `/api/users/managers` route. Ensure the endpoint returns the property names and types expected by the `Managers` record.

### Travel service

Implement both Travel APIs consumed by `TravelClient`:

1. `GET /api/travel/dashboard/general` returns one `GlobalTravelsData` object with `NumberOfOrginizedTravels`, `TotalIncome`, `UpcomingDeparturs`, and `monthlyIncoms`. Each monthly item contains `year`, `month`, and `income`.
2. `GET /api/travel/dashboard/managers?ids=<uuid>&ids=<uuid>` returns a JSON array of `ManagersTravelData` records. Each record contains `managerId`, `ManagerTravels`, and `ManagerIncome`. The IDs come from the manager list returned by User; define whether managers with no travel data are omitted (the Admin service currently fills those with zero values).

The Travel source currently has no controller implementing these dashboard paths. Its existing destination controller does not satisfy this contract.

### Connectivity

The Feign clients currently use fixed service URLs: `http://USER-SERVICE:8081` and `http://TRAVEL-SERVICE:8082`. Make those hostnames resolvable in the deployment/network where Admin runs, or externalize the URLs and configure them for the target environment.

## Run and test

The service is a module of the backend Maven project. From the backend root:

```bash
./mvnw -pl admin test
./mvnw -pl admin spring-boot:run
```

The service listens on port `8084` by default.
