# REST API Changes (v2.0.0 sketch)

## Goals

- Adopt a more RESTful (Level 2/2.5) API spec
- Fix the weirdness of the current API (e.g. 404ing when there are no arrivals)
- Be the "gold standard" CTA transit API given the official API is not great
- Build a solid API foundation for my web front-end and future mobile/watch app

## 1. Existing endpoints

Where each current endpoint ends up. **Action:** keep / move / change / merge / remove.

### Buses

| ID | Current path          | Returns | Action | New path                           | Notes |
|----|-----------------------|---------|--------|------------------------------------|-------|
| B1 | `GET /api/buses/{id}` | `Bus`   | change | `GET /v1/bus/vehicles/{vehicleId}` |       |

### Bus routes

| ID | Current path                                               | Returns             | Action | New path                                  | Notes                                               |
|----|------------------------------------------------------------|---------------------|--------|-------------------------------------------|-----------------------------------------------------|
| R1 | `GET /api/routes`                                          | `List<Route>`       | change | `GET /v1/bus/routes`                      |                                                     |
| R2 | `GET /api/routes/{routeId}/directions`                     | `List<String>`      | change | `GET /v1/bus/routes/{routeId}/directions` |                                                     |
| R3 | `GET /api/routes/{routeId}/directions/{direction}/stops`   | `List<Stop>`        | remove |                                           | `/stops` will support routeId and direction filters |
| R4 | `GET /api/routes/{routeId}/directions/{direction}/detours` | `List<Detour>`      | remove |                                           | `/detours` will be a top-level resource             |
| R5 | `GET /api/routes/{routeId}/stops/{stopId}/arrivals`        | `List<StopArrival>` | remove |                                           | `/arrivals` will be under `/stops ` and `/vehicles` |

### Trains

| ID | Current path            | Returns | Action | New path                   | Notes |
|----|-------------------------|---------|--------|----------------------------|-------|
| T1 | `GET /api/trains/{run}` | `Train` | change | `GET /v1/train/runs/{run}` |       |

### Train stations

| ID | Current path                             | Returns                | Action | New path                                      | Notes                                       |
|----|------------------------------------------|------------------------|--------|-----------------------------------------------|---------------------------------------------|
| S1 | `GET /api/stations`                      | `List<Station>`        | change | `GET /v1/train/stations`                      |                                             |
| S2 | `GET /api/stations/{stationId}/arrivals` | `List<StationArrival>` | change | `GET /v1/train/stations/{stationId}/arrivals` | `/arrivals` will also be under `/platforms` |

## 2. New endpoints

Only endpoints with no current equivalent. Moved or renamed ones stay in section 1.

### New bus endpoints

| ID | New path                                    | Returns         | Purpose                                                                                                                     |
|----|---------------------------------------------|-----------------|-----------------------------------------------------------------------------------------------------------------------------|
| N1 | `GET /v1/bus/routes/{routeId}`              | `Route`         | An endpoint for retrieving a route by its ID                                                                                |
| N2 | `GET /v1/bus/detours`                       | `List<Detour>`  | A new top-level resource that allows for retrieving all detours instead of just those associated with a route and direction |
| N3 | `GET /v1/bus/stops`                         | `List<Stop>`    | A new top-level resource that allows for retrieving all stops instead of just those associated with a route and direction   |
| N4 | `GET /v1/bus/stops/{stopId}/arrivals`       | `List<Arrival>` | A more generic bus stop arrival endpoint that does not require route ID and direction, though those can be used as filters  |
| N5 | `GET /v1/bus/vehicles`                      | `List<Vehicle>` | Filters for vehicleId and routeId. Might 400 on no filter?                                                                  |
| N6 | `GET /v1/bus/vehicles/{vehicleId}/arrivals` | `List<Arrival>` | A "follow-like" endpoint where you can follow a specific bus' arrivals                                                      |

### New train endpoints

| ID | New path                                        | Returns          | Purpose                                                                                                     |
|----|-------------------------------------------------|------------------|-------------------------------------------------------------------------------------------------------------|
| M1 | `GET /v1/train/stations/{stationId}`            | `Station`        | An endpoint for retrieving a station by its ID                                                              |
| M2 | `GET /v1/train/stations/{stationId}/platforms`  | `List<Platform>` | An endpoint for retrieving a station's sides/platforms (technically stop ID in the CTA API)                 |
| M3 | `GET /v1/train/platforms/{platformId}`          | `Platform`       | An endpoint for retrieving a platform by its ID                                                             |
| M4 | `GET /v1/train/platforms/{platformId}/arrivals` | `List<Arrival>`  | An endpoint for retrieving arrivals on a specific platform (stop ID in the CTA API)                         |
| M5 | `GET /v1/train/locations`                       | `List<Location>` | An endpoint for retrieving train locations, filterable by line. Not sure if there is a better name for this |

### New alert endpoints

| ID | New path           | Returns         | Purpose                                                                                                                                         |
|----|--------------------|-----------------|-------------------------------------------------------------------------------------------------------------------------------------------------|
| O1 | `GET /v1/services` | `List<Service>` | An endpoint for retrieving bus/train services and their status, with various filters included. Unsure if /health should be appended to the path |
| O2 | `GET /v1/alerts`   | `List<Alert>`   | An endpoint for retrieving alerts, filterable by route ID, station ID, etc.                                                                     |

## 3. New resource layout

The full set of paths after the changes, from both sections above. Tag each with its ID.

```
/v1
├── /bus
│   ├── /routes                                  (R1)
│   │   └── /{routeId}                           (N1)
│   │       └── /directions                      (R2)
│   ├── /stops                                   (N3)
│   │   └── /{stopId}
│   │       └── /arrivals                        (N4)
│   ├── /vehicles                                (N5)
│   │   └── /{vehicleId}                         (B1)
│   │       └── /arrivals                        (N6)
│   └── /detours                                 (N2)
├── /train
│   ├── /runs
│   │   └── /{run}                               (T1)
│   ├── /stations                                (S1)
│   │   └── /{stationId}                         (M1)
│   │       ├── /arrivals                        (S2)
│   │       └── /platforms                       (M2)
│   ├── /platforms
│   │   └── /{platformId}                        (M3)
│   │       └── /arrivals                        (M4)
│   └── /locations                               (M5)
├── /services                                    (O1)
└── /alerts                                      (O2)
```

## 4. Endpoint details

Only for endpoints that are new or whose parameters, response or errors change. A path-only move needs just its row in section 1.

### 4.1 Changed endpoints

#### B1 : `GET /v1/bus/vehicles/{vehicleId}`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response changes:**

**Error changes:**

#### R1 : `GET /v1/bus/routes`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response changes:**

**Error changes:**

#### R2 : `GET /v1/bus/routes/{routeId}/directions`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response changes:**

**Error changes:**

#### T1 : `GET /v1/train/runs/{run}`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response changes:**

**Error changes:**

#### S1 : `GET /v1/train/stations`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response changes:**

**Error changes:**

#### S2 : `GET /v1/train/stations/{stationId}/arrivals`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response changes:**

**Error changes:**

### 4.2 New endpoints

#### N1 : `GET /v1/bus/routes/{routeId}`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response `200`**

```json
{
}
```

**Errors**

| Status | When |
|--------|------|
| | |

#### N2 : `GET /v1/bus/detours`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response `200`**

```json
{
}
```

**Errors**

| Status | When |
|--------|------|
| | |

#### N3 : `GET /v1/bus/stops`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response `200`**

```json
{
}
```

**Errors**

| Status | When |
|--------|------|
| | |

#### N4 : `GET /v1/bus/stops/{stopId}/arrivals`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response `200`**

```json
{
}
```

**Errors**

| Status | When |
|--------|------|
| | |

#### N5 : `GET /v1/bus/vehicles`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response `200`**

```json
{
}
```

**Errors**

| Status | When |
|--------|------|
| | |

#### N6 : `GET /v1/bus/vehicles/{vehicleId}/arrivals`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response `200`**

```json
{
}
```

**Errors**

| Status | When |
|--------|------|
| | |

#### M1 : `GET /v1/train/stations/{stationId}`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response `200`**

```json
{
}
```

**Errors**

| Status | When |
|--------|------|
| | |

#### M2 : `GET /v1/train/stations/{stationId}/platforms`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response `200`**

```json
{
}
```

**Errors**

| Status | When |
|--------|------|
| | |

#### M3 : `GET /v1/train/platforms/{platformId}`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response `200`**

```json
{
}
```

**Errors**

| Status | When |
|--------|------|
| | |

#### M4 : `GET /v1/train/platforms/{platformId}/arrivals`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response `200`**

```json
{
}
```

**Errors**

| Status | When |
|--------|------|
| | |

#### M5 : `GET /v1/train/locations`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response `200`**

```json
{
}
```

**Errors**

| Status | When |
|--------|------|
| | |

#### O1 : `GET /v1/services`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response `200`**

```json
{
}
```

**Errors**

| Status | When |
|--------|------|
| | |

#### O2 : `GET /v1/alerts`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response `200`**

```json
{
}
```

**Errors**

| Status | When |
|--------|------|
| | |

## 5. Cross-cutting decisions

- **Versioning** (`/api/v2/...`, header, or none):
- **Naming** (resource names, path and query parameters):
- **Empty results** (e.g. a valid stop with no arrivals: `200 []` or `404`):
- **Unknown IDs:**
- **Error body format:**
- **Pagination / filtering / sorting:**
- **Caching:**

## 6. Migration

- **Breaking changes:**
- **Old paths** (removed immediately, redirected, or deprecated for a period):
- **Docs to update** (`README.md`, `CHANGELOG.md`):

## Open questions

- [ ]
