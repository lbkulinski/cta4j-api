# REST API Changes (v2.0.0 sketch)

## Goals

- Adopt a more RESTful (Level 2/2.5) API spec
- Fix the weirdness of the current API (e.g. 404ing when there are no arrivals)
- Be the "gold standard" CTA transit API given the official API is not great
- Build a solid API foundation for my web front-end and future mobile/watch app

## 1. Existing endpoints

Where each current endpoint ends up. **Action:** keep / move / change / merge / remove.

### Buses

| ID | Current path          | Returns | Action | New path                            | Notes |
|----|-----------------------|---------|--------|-------------------------------------|-------|
| B1 | `GET /api/buses/{id}` | `Bus`   | change | `GET /api/bus/vehicles/{vehicleId}` |       |

### Bus routes

| ID | Current path                                               | Returns             | Action | New path                                                     | Notes                                               |
|----|------------------------------------------------------------|---------------------|--------|--------------------------------------------------------------|-----------------------------------------------------|
| R1 | `GET /api/routes`                                          | `List<Route>`       | change | `GET /api/bus/routes`                                        |                                                     |
| R2 | `GET /api/routes/{routeId}/directions`                     | `List<String>`      | change | `GET /api/bus/routes/{routeId}/directions`                   |                                                     |
| R3 | `GET /api/routes/{routeId}/directions/{direction}/stops`   | `List<Stop>`        | change | `GET /api/bus/routes/{routeId}/directions/{direction}/stops` | `/stops` will also be a top-level resource          |
| R4 | `GET /api/routes/{routeId}/directions/{direction}/detours` | `List<Detour>`      | remove |                                                              | `/detours` will be a top-level resource             |
| R5 | `GET /api/routes/{routeId}/stops/{stopId}/arrivals`        | `List<StopArrival>` | remove |                                                              | `/arrivals` will be under `/stops ` and `/vehicles` |

### Trains

| ID | Current path            | Returns | Action | New path                             | Notes |
|----|-------------------------|---------|--------|--------------------------------------|-------|
| T1 | `GET /api/trains/{run}` | `Train` | change | `GET /api/train/runs/{run}` |       |

### Train stations

| ID | Current path                             | Returns                | Action | New path                                       | Notes                                       |
|----|------------------------------------------|------------------------|--------|------------------------------------------------|---------------------------------------------|
| S1 | `GET /api/stations`                      | `List<Station>`        | change | `GET /api/train/stations`                      |                                             |
| S2 | `GET /api/stations/{stationId}/arrivals` | `List<StationArrival>` | change | `GET /api/train/stations/{stationId}/arrivals` | `/arrivals` will also be under `/platforms` |

## 2. New endpoints

Only endpoints with no current equivalent. Moved or renamed ones stay in section 1.

### New bus endpoints

| ID | New path                                         | Returns          | Purpose                                                                                                                      |
|----|--------------------------------------------------|------------------|------------------------------------------------------------------------------------------------------------------------------|
| N1 | `GET /api/bus/detours`                           | `List<Detour>`   | A new top-level resource that allows for retrieveing all detours instead of just those associated with a route and direction |
| N2 | `GET /api/bus/stops`                             | `List<Stop>`     | A new top-level resource that allows for retrieveing all stops instead of just those associated with a route and direction   |
| N3 | `GET /api/bus/stops/{stopId}/arrivals`           | `List<Arrival>`  | A more generic bus stop arrival endpoint that does not require route ID and direction, though those can be used as filters   |
| N4 | `GET /api/bus/vehicles/{vehicleId}/arrivals`     | `List<Arrival>`  | A "follow-like" endpoint where you can follow a specific bus' arrivals                                                       |

### New train endpoints

| ID | New path                                         | Returns          | Purpose                                                                                                     |
|----|--------------------------------------------------|------------------|-------------------------------------------------------------------------------------------------------------|
| M1 | `GET /api/train/stations/{stationId}/platforms`  | `List<Platform>` | An endpoint for retrieving a station's sides/platforms (technically stop ID in the CTA API)                 |
| M2 | `GET /api/train/platforms/{platformId}/arrivals` | `List<Arrival>`  | An endpoint for retrieving arrivals on a specific platform (stop ID in the CTA API)                         |
| M3 | `GET /api/train/locations`                       | `List<Location>` | An endpoint for retrieving train locations, filterable by line. Not sure if there is a better name for this |

### New alert endpoints

| ID | New path            | Returns         | Purpose                                                                                                                                         |
|----|---------------------|-----------------|-------------------------------------------------------------------------------------------------------------------------------------------------|
| O1 | `GET /api/services` | `List<Service>` | An endpoint for retrieving bus/train services and their status, with various filters included. Unsure if /health should be appended to the path |
| O2 | `GET /api/alerts`   | `List<Alert>`   | An endpoint for retrieving alerts, filterable by route ID, station ID, etc.                                                                     |

## 3. New resource layout

The full set of paths after the changes, from both sections above. Tag each with its ID.

```
/api
├── /bus
│   ├── /routes                                  (R1)
│   │   └── /{routeId}
│   │       └── /directions                      (R2)
│   │           └── /{direction}
│   │               └── /stops                   (R3)
│   ├── /stops                                   (N2)
│   │   └── /{stopId}
│   │       └── /arrivals                        (N3)
│   ├── /vehicles
│   │   └── /{vehicleId}                         (B1)
│   │       └── /arrivals                        (N4)
│   └── /detours                                 (N1)
├── /train
│   ├── /runs
│   │   └── /{run}                               (T1)
│   ├── /stations                                (S1)
│   │   └── /{stationId}
│   │       ├── /arrivals                        (S2)
│   │       └── /platforms                       (M1)
│   ├── /platforms
│   │   └── /{platformId}
│   │       └── /arrivals                        (M2)
│   └── /locations                               (M3)
├── /services                                    (O1)
└── /alerts                                      (O2)
```

## 4. Endpoint details

Only for endpoints that are new or whose parameters, response or errors change. A path-only move needs just its row in section 1.

### 4.1 Changed endpoints

#### E_ : `GET /api/...`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
| | | | | |

**Response changes:**

**Error changes:**

### 4.2 New endpoints

#### N_ : `GET /api/...`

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
