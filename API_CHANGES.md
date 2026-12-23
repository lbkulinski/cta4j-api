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
| R5 | `GET /api/routes/{routeId}/stops/{stopId}/arrivals`        | `List<StopArrival>` | remove |                                           | `/arrivals` will be under `/stops` and `/vehicles`  |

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

| ID | New path                                        | Returns               | Purpose                                                                                     |
|----|-------------------------------------------------|-----------------------|---------------------------------------------------------------------------------------------|
| M1 | `GET /v1/train/stations/{stationId}`            | `Station`             | An endpoint for retrieving a station by its ID                                              |
| M2 | `GET /v1/train/stations/{stationId}/platforms`  | `List<Platform>`      | An endpoint for retrieving a station's sides/platforms (technically stop ID in the CTA API) |
| M3 | `GET /v1/train/platforms/{platformId}`          | `Platform`            | An endpoint for retrieving a platform by its ID                                             |
| M4 | `GET /v1/train/platforms/{platformId}/arrivals` | `List<Arrival>`       | An endpoint for retrieving arrivals on a specific platform (stop ID in the CTA API)         |
| M5 | `GET /v1/train/locations`                       | `List<TrainLocation>` | An endpoint for retrieving train locations, filterable by line                              |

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

## 4. Cross-cutting decisions

Decide these first; most per-endpoint error rows and model fields follow from them.

- **Versioning** (`/api/v2/...`, header, or none): `/v1` path prefix (`api.cta4j.com/v1`)
- **Naming** (resource names, path and query parameters):
- **Empty results** (e.g. a valid stop with no arrivals: `200 []` or `404`):
- **Unknown IDs:**
- **Error body format:**
- **Pagination / filtering / sorting:**
- **Caching:**

## 5. Models

Response shapes are defined once here; endpoints in section 6 link to them.

### 5.1 New models

Models that replace a current one have a **Was** column holding the current field each new field comes from
(`id`, or `coordinates.heading` if it moved), and is empty if the field is new. Current fields that are dropped go under
**Removed**, with where to get them now (e.g. `arrivals` → use N6). Note any change in a field's meaning or
nullability in **Notes**, since a matching **Was** won't show it.

#### Vehicle

_Replaces [`Bus`](#52-current-models-reference)_ · Returned by B1, N5

| Field         | Type          | Nullable | Was           | Notes                                      |
|---------------|---------------|----------|---------------|--------------------------------------------|
| `id`          | `String`      | No       | `id`          |                                            |
| `routeId`     | `String`      | No       | `route`       |                                            |
| `destination` | `String`      | No       | `destination` |                                            |
| `coordinates` | `Coordinates` | No       | `coordinates` | Nested: `latitude`, `longitude`, `heading` |
| `delayed`     | `boolean`     | No       | `delayed`     | No longer `Boolean`                        |

**Removed:**
- `arrivals` → use N6

```json
{
  "id": "1612",
  "routeId": "77",
  "destination": "Cumberland",
  "coordinates": {
    "latitude": 41.9380980900356,
    "longitude": -87.6374549865723,
    "heading": 165
  },
  "delayed": false
}
```

#### Route

_Replaces [`Route`](#52-current-models-reference)_ · Returned by R1, N1

| Field        | Type     | Nullable | Was    | Notes |
|--------------|----------|----------|--------|-------|
| `id`         | `String` | No       | `id`   |       |
| `name`       | `String` | No       | `name` |       |
| `color`      | `String` | No       |        |       |
| `designator` | `String` | No       |        |       |

**Removed:**

```json
{
  "id": "36",
  "name": "Broadway",
  "color": "#cc66ff",
  "designator": "36"
}
```

#### Stop

_Replaces [`Stop`](#52-current-models-reference)_ · Returned by N3

| Field            | Type            | Nullable | Was    | Notes |
|------------------|-----------------|----------|--------|-------|
| `id`             | `String`        | No       | `id`   |       |
| `name`           | `String`        | No       | `name` |       |
| `latitude`       | `BigDecimal`    | No       |        |       |
| `longitude`      | `BigDecimal`    | No       |        |       |
| `detoursAdded`   | `List<Integer>` | Yes      |        |       |
| `detoursRemoved` | `List<Integer>` | Yes      |        |       |
| `adaAccessible`  | `Boolean`       | Yes      |        |       |

**Removed:**

```json
{
  "id": "1922",
  "name": "Clark & School/Aldine",
  "latitude": 41.941617,
  "longitude": -87.652007999998
}
```

#### Detour

_Replaces [`Detour`, `DetourRouteDirection`](#52-current-models-reference)_ · Returned by N2

| Field             | Type                   | Nullable | Was               | Notes                                                                 |
|-------------------|------------------------|----------|-------------------|-----------------------------------------------------------------------|
| `id`              | `String`               | No       | `id`              |                                                                       |
| `version`         | `String`               | No       | `version`         |                                                                       |
| `active`          | `boolean`              | No       | `active`          | No longer `Boolean`                                                   |
| `description`     | `String`               | No       | `description`     |                                                                       |
| `routeDirections` | `List<RouteDirection>` | No       | `routeDirections` | Element type was `DetourRouteDirection`; its `route` is now `routeId` |
| `startTime`       | `Instant`              | No       | `startTime`       |                                                                       |
| `endTime`         | `Instant`              | No       | `endTime`         |                                                                       |

**Removed:**

```json
{
  "id": "3A83B010-11F1-4356-BB0F-8D5739F798B6",
  "version": "3",
  "active": true,
  "description": "030_NB_B634-26",
  "routeDirections": [
    {
      "routeId": "30",
      "direction": "Northbound"
    }
  ],
  "startTime": "2026-12-14T12:00:00Z",
  "endTime": "2026-12-20T05:45:00Z"
}
```

#### Arrival (bus)

_Replaces [`StopArrival`, `UpcomingBusArrival`](#52-current-models-reference)_
· Returned by N4, N6

| Field            | Type            | Nullable | Was                        | Notes                                       |
|------------------|-----------------|----------|----------------------------|---------------------------------------------|
| `stop`           | `Stop`          | No       | `stopId`, `stopName`       | Nested: `id`, `name`                        |
| `vehicleId`      | `String`        | No       | `vehicleId`                |                                             |
| `distanceToStop` | `BigInteger`    | No       | `distanceToStop`           |                                             |
| `route`          | `Route`         | No       | `route`, `routeDesignator` | Nested: `id`, `designator`                  |
| `direction`      | `String`        | No       | `routeDirection`           |                                             |
| `destination`    | `String`        | No       | `destination`              |                                             |
| `arrivalTime`    | `Instant`       | No       | `arrivalTime`              | Departure time when `departing` is `true`   |
| `delayed`        | `boolean`       | No       | `delayed`                  | No longer `Boolean`                         |
| `departing`      | `boolean`       | No       | `predictionType`           | `true` when `predictionType` is `DEPARTURE` |
| `dynamicAction`  | `DynamicAction` | No       |                            |                                             |

**Enums**

- `DynamicAction`:
  - `NONE`
  - `CANCELLED`
  - `REASSIGNED`
  - `SHIFTED`
  - `EXPRESSED`
  - `STOPS_AFFECTED`
  - `NEW_TRIP`
  - `PARTIAL_TRIP`
  - `PARTIAL_TRIP_NEW`
  - `DELAYED_CANCEL`
  - `ADDED_STOP`
  - `UNKNOWN_DELAY`
  - `UNKNOWN_DELAY_NEW`
  - `INVALIDATED_TRIP`
  - `INVALIDATED_TRIP_NEW`
  - `CANCELLED_TRIP_NEW`
  - `STOPS_AFFECTED_NEW`

**Removed:**
- `etaMinutes`, `etaLabel` → compute from `arrivalTime`

```json
{
  "stop": {
    "id": "5561",
    "name": "Milwaukee & Spaulding"
  },
  "vehicleId": "8236",
  "distanceToStop": 12783,
  "route": {
    "id": "56",
    "designator": "56"
  },
  "direction": "Northbound",
  "destination": "Jefferson Park Blue Line",
  "arrivalTime": "2026-12-20T18:33:00Z",
  "delayed": false,
  "departing": false,
  "dynamicAction": "NONE"
}
```

#### Arrival (train)

_Replaces [`StationArrival`, `UpcomingTrainArrival`](#52-current-models-reference)_
· Returned by S2, M4

| Field         | Type          | Nullable | Was                                    | Notes                                                                 |
|---------------|---------------|----------|----------------------------------------|-----------------------------------------------------------------------|
| `run`         | `String`      | No       | `run`                                  |                                                                       |
| `station`     | `Station`     | No       | `stationId`, `stationName`             | Nested: `id`, `name`                                                  |
| `platform`    | `Platform`    | No       | `stopId`, `stopDescription`            | Nested: `id`, `description`                                           |
| `line`        | `TrainLine`   | Yes      | `route`                                | Was `TrainRoute`; `N_A` is now `null`                                 |
| `destination` | `Destination` | No       | `destinationStopId`, `destinationName` | Nested: `stationId`, `name`; SDK docs describe the ID as a station ID |
| `arrivalTime` | `Instant`     | No       | `arrivalTime`                          |                                                                       |
| `approaching` | `boolean`     | No       | `approaching`                          | No longer `Boolean`                                                   |
| `scheduled`   | `boolean`     | No       | `scheduled`                            | No longer `Boolean`                                                   |
| `delayed`     | `boolean`     | No       | `delayed`                              | No longer `Boolean`                                                   |
| `faulted`     | `boolean`     | No       | `faulted`                              | No longer `Boolean`                                                   |

**Enums**

- `TrainLine`:
  - `RED`
  - `BLUE`
  - `BROWN`
  - `GREEN`
  - `ORANGE`
  - `PURPLE`
  - `PINK`
  - `YELLOW`

**Removed:**
- `direction` → no replacement
- `predictionTime` → no replacement
- `flags` → no replacement
- `latitude`, `longitude`, `heading` → use T1 or M5
- `etaMinutes`, `etaLabel` → compute from `arrivalTime`

```json
{
  "run": "429",
  "station": {
    "id": "40360",
    "name": "Southport"
  },
  "platform": {
    "id": "30071",
    "description": "Service toward Loop"
  },
  "line": "BROWN",
  "destination": {
    "stationId": "30249",
    "name": "Loop"
  },
  "arrivalTime": "2026-12-21T23:56:12Z",
  "approaching": true,
  "scheduled": false,
  "delayed": false,
  "faulted": false
}
```

#### Run

_Replaces [`Train`, `TrainCoordinates`](#52-current-models-reference)_ · Returned by T1

| Field         | Type            | Nullable | Was           | Notes                                      |
|---------------|-----------------|----------|---------------|--------------------------------------------|
| `coordinates` | `Coordinates`   | Yes      | `coordinates` | Nested: `latitude`, `longitude`, `heading` |
| `arrivals`    | `List<Arrival>` | No       | `arrivals`    |                                            |

**Removed:**

```json
{
  "coordinates": {
    "latitude": 41.92973,
    "longitude": -87.70854,
    "heading": 301
  },
  "arrivals": [
    {
      "run": "103",
      "line": "BLUE",
      "station": {
        "id": "40060",
        "name": "Belmont"
      },
      "platform": {
        "id": "30012",
        "description": "Service toward O'Hare"
      },
      "destination": {
        "stationId": "30171",
        "name": "O'Hare"
      },
      "arrivalTime": "2026-12-22T17:58:26Z",
      "approaching": true,
      "scheduled": false,
      "delayed": false,
      "faulted": false
    }
  ]
}
```

#### Station

_Replaces [`Station`](#52-current-models-reference)_ · Returned by S1, M1

| Field             | Type             | Nullable | Was    | Notes                                      |
|-------------------|------------------|----------|--------|--------------------------------------------|
| `id`              | `String`         | No       | `id`   |                                            |
| `name`            | `String`         | No       | `name` |                                            |
| `descriptiveName` | `String`         | No       |        |                                            |
| `latitude`        | `BigDecimal`     | No       |        |                                            |
| `longitude`       | `BigDecimal`     | No       |        |                                            |
| `adaAccessible`   | `boolean`        | No       |        |                                            |
| `lines`           | `Set<TrainLine>` | No       |        | Union of the lines served by its platforms |

**Removed:**

```json
{
  "id": "41090",
  "name": "Monroe",
  "descriptiveName": "Monroe (Red Line)",
  "latitude": 41.880745,
  "longitude": -87.627696,
  "adaAccessible": false,
  "lines": [
    "RED"
  ]
}
```

#### Platform

Returned by M2, M3

| Field       | Type             | Nullable | Notes                                                                                                              |
|-------------|------------------|----------|--------------------------------------------------------------------------------------------------------------------|
| `id`        | `String`         | No       |                                                                                                                    |
| `stationId` | `String`         | No       |                                                                                                                    |
| `name`      | `String`         | No       |                                                                                                                    |
| `direction` | `Direction`      | No       | Direction of travel for this platform                                                                              |
| `lines`     | `Set<TrainLine>` | No       | Lines this platform serves; can be a subset of its station's lines, and empty if the data has none (e.g. Sheridan) |

**Enums**

- `Direction`:
  - `NORTH`
  - `SOUTH`
  - `EAST`
  - `WEST`

```json
{
  "id": "30211",
  "stationId": "41090",
  "name": "Monroe (Howard-bound)",
  "direction": "NORTH",
  "lines": [
    "RED"
  ]
}
```

#### TrainLocation

Returned by M5

| Field         | Type          | Nullable | Notes                                        |
|---------------|---------------|----------|----------------------------------------------|
| `run`         | `String`      | No       |                                              |
| `line`        | `TrainLine`   | Yes      |                                              |
| `nextStation` | `Station`     | No       | Nested: `stationId`, `stopId`, `stationName` |
| `destination` | `Destination` | No       | Nested: `stationId`, `name`                  |
| `arrivalTime` | `Instant`     | No       |                                              |
| `approaching` | `boolean`     | No       |                                              |
| `delayed`     | `boolean`     | No       |                                              |
| `coordinates` | `Coordinates` | No       | Nested: `latitude`, `longitude`, `heading`   |

```json
{
  "run": "105",
  "line": "BLUE",
  "nextStation": {
    "stationId": "40320",
    "stopId": "30062",
    "stationName": "Division"
  },
  "destination": {
    "stationId": "30171",
    "name": "O'Hare"
  },
  "arrivalTime": "2026-12-23T19:07:57Z",
  "approaching": true,
  "delayed": false,
  "coordinates": {
    "latitude": "41.90173",
    "longitude": "-87.66399",
    "heading": "302"
  },
}
```

#### Service

Returned by O1

| Field | Type | Nullable | Notes |
|-------|------|----------|-------|
|       |      |          |       |

```json
{
}
```

#### Alert

Returned by O2

| Field | Type | Nullable | Notes |
|-------|------|----------|-------|
|       |      |          |       |

```json
{
}
```

### 5.2 Current models (reference)

The current DTOs, for the **Was** columns. Fields are `String` unless typed. All fields are currently
non-null.

| Model                  | Fields                                                                                                                                                                                                                                                                                         | Returned by    |
|------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------|
| `Bus`                  | `id`, `route`, `destination`, `delayed: Boolean`, `coordinates: BusCoordinates`, `arrivals: List<UpcomingBusArrival>`                                                                                                                                                                          | B1             |
| `BusCoordinates`       | `latitude: BigDecimal`, `longitude: BigDecimal`, `heading: Integer`                                                                                                                                                                                                                            | via `Bus`      |
| `UpcomingBusArrival`   | `predictionType: BusPredictionType`, `stopName`, `stopId`, `vehicleId`, `distanceToStop: BigInteger`, `route`, `routeDesignator`, `routeDirection`, `destination`, `arrivalTime: Instant`, `delayed: Boolean`                                                                                  | via `Bus`      |
| `StopArrival`          | Same fields as `UpcomingBusArrival`                                                                                                                                                                                                                                                            | R5             |
| `Route`                | `id`, `name`                                                                                                                                                                                                                                                                                   | R1             |
| `Stop`                 | `id`, `name`                                                                                                                                                                                                                                                                                   | R3             |
| `Detour`               | `id`, `version`, `active: Boolean`, `description`, `routeDirections: List<DetourRouteDirection>`, `startTime: Instant`, `endTime: Instant`                                                                                                                                                      | R4             |
| `DetourRouteDirection` | `route`, `direction`                                                                                                                                                                                                                                                                           | via `Detour`   |
| `Train`                | `coordinates: TrainCoordinates`, `arrivals: List<UpcomingTrainArrival>`                                                                                                                                                                                                                        | T1             |
| `TrainCoordinates`     | `latitude: BigDecimal`, `longitude: BigDecimal`, `heading: Integer`                                                                                                                                                                                                                            | via `Train`    |
| `UpcomingTrainArrival` | `stationId`, `stopId`, `stationName`, `stopDescription`, `run`, `route: TrainRoute`, `destinationStopId`, `destinationName`, `direction: Integer`, `predictionTime: Instant`, `arrivalTime: Instant`, `approaching: Boolean`, `scheduled: Boolean`, `delayed: Boolean`, `faulted: Boolean`, `flags` | via `Train`    |
| `StationArrival`       | `UpcomingTrainArrival` fields + `latitude: BigDecimal`, `longitude: BigDecimal`, `heading: Integer`                                                                                                                                                                                            | S2             |
| `Station`              | `id`, `name`                                                                                                                                                                                                                                                                                   | S1             |

**Enums**

- `BusPredictionType`: `ARRIVAL`, `DEPARTURE`
- `TrainRoute`: `RED`, `BLUE`, `BROWN`, `GREEN`, `ORANGE`, `PURPLE`, `PINK`, `YELLOW`, `N_A`

## 6. Endpoint details

One entry per endpoint, in resource-layout order. Endpoints that replace a current one have a _Replaces_ line and a
**Breaking changes vs current** list; the spec above that list is the full new contract. Error rows use the conventions
from section 4.

### 6.1 Bus

#### R1 : `GET /v1/bus/routes`

_Replaces `GET /api/routes`_

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
|      |                        |      |          |       |

**Response `200`:** `List<`[`Route`](#route)`>`

**Errors**

| When | Status | Notes |
|------|--------|-------|
|      |        |       |

**Breaking changes vs current**

- Path: `/api/routes` → `/v1/bus/routes`

#### N1 : `GET /v1/bus/routes/{routeId}`

**Why:**

**Parameters**

| Name    | In (path/query/header) | Type   | Required | Notes |
|---------|------------------------|--------|----------|-------|
| routeId | path                   | String | Yes      |       |

**Response `200`:** [`Route`](#route)

**Errors**

| When               | Status | Notes |
|--------------------|--------|-------|
| Unknown `routeId`  |        |       |

#### R2 : `GET /v1/bus/routes/{routeId}/directions`

_Replaces `GET /api/routes/{routeId}/directions`_

**Why:**

**Parameters**

| Name    | In (path/query/header) | Type   | Required | Notes |
|---------|------------------------|--------|----------|-------|
| routeId | path                   | String | Yes      |       |

**Response `200`:** TBD (currently `List<String>`)

**Errors**

| When                              | Status | Notes           |
|-----------------------------------|--------|-----------------|
| Unknown `routeId`                 |        | Currently `404` |
| Valid route, no directions found  |        | Currently `404` |

**Breaking changes vs current**

- Path: `/api/routes/{routeId}/directions` → `/v1/bus/routes/{routeId}/directions`

#### N3 : `GET /v1/bus/stops`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
|      |                        |      |          |       |

**Response `200`:** `List<`[`Stop`](#stop)`>`

**Errors**

| When | Status | Notes |
|------|--------|-------|
|      |        |       |

#### N4 : `GET /v1/bus/stops/{stopId}/arrivals`

**Why:**

**Parameters**

| Name   | In (path/query/header) | Type   | Required | Notes |
|--------|------------------------|--------|----------|-------|
| stopId | path                   | String | Yes      |       |

**Response `200`:** `List<`[`Arrival`](#arrival-bus)`>`

**Errors**

| When                      | Status | Notes |
|---------------------------|--------|-------|
| Unknown `stopId`          |        |       |
| Valid stop, no arrivals   |        |       |

#### N5 : `GET /v1/bus/vehicles`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
|      |                        |      |          |       |

**Response `200`:** `List<`[`Vehicle`](#vehicle)`>`

**Errors**

| When | Status | Notes |
|------|--------|-------|
|      |        |       |

#### B1 : `GET /v1/bus/vehicles/{vehicleId}`

_Replaces `GET /api/buses/{id}`_

**Why:**

Get a single vehicle by its ID

**Parameters**

| Name      | In (path/query/header) | Type   | Required | Notes |
|-----------|------------------------|--------|----------|-------|
| vehicleId | path                   | String | Yes      |       |

**Response `200`:** [`Vehicle`](#vehicle)

**Errors**

| When                | Status | Notes           |
|---------------------|--------|-----------------|
| Unknown `vehicleId` |        | Currently `404` |

**Breaking changes vs current**

- Path: `/api/buses/{id}` → `/v1/bus/vehicles/{vehicleId}`
- Response type: `Bus` → [`Vehicle`](#vehicle)

#### N6 : `GET /v1/bus/vehicles/{vehicleId}/arrivals`

**Why:**

**Parameters**

| Name      | In (path/query/header) | Type   | Required | Notes |
|-----------|------------------------|--------|----------|-------|
| vehicleId | path                   | String | Yes      |       |

**Response `200`:** `List<`[`Arrival`](#arrival-bus)`>`

**Errors**

| When                        | Status | Notes |
|-----------------------------|--------|-------|
| Unknown `vehicleId`         |        |       |
| Valid vehicle, no arrivals  |        |       |

#### N2 : `GET /v1/bus/detours`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
|      |                        |      |          |       |

**Response `200`:** `List<`[`Detour`](#detour)`>`

**Errors**

| When | Status | Notes |
|------|--------|-------|
|      |        |       |

### 6.2 Train

#### T1 : `GET /v1/train/runs/{run}`

_Replaces `GET /api/trains/{run}`_

**Why:**

**Parameters**

| Name | In (path/query/header) | Type   | Required | Notes |
|------|------------------------|--------|----------|-------|
| run  | path                   | String | Yes      |       |

**Response `200`:** [`Run`](#run)

**Errors**

| When          | Status | Notes           |
|---------------|--------|-----------------|
| Unknown `run` |        | Currently `404` |

**Breaking changes vs current**

- Path: `/api/trains/{run}` → `/v1/train/runs/{run}`
- Response type: `Train` → [`Run`](#run)

#### S1 : `GET /v1/train/stations`

_Replaces `GET /api/stations`_

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
|      |                        |      |          |       |

**Response `200`:** `List<`[`Station`](#station)`>`

**Errors**

| When | Status | Notes |
|------|--------|-------|
|      |        |       |

**Breaking changes vs current**

- Path: `/api/stations` → `/v1/train/stations`

#### M1 : `GET /v1/train/stations/{stationId}`

**Why:**

**Parameters**

| Name      | In (path/query/header) | Type   | Required | Notes |
|-----------|------------------------|--------|----------|-------|
| stationId | path                   | String | Yes      |       |

**Response `200`:** [`Station`](#station)

**Errors**

| When                | Status | Notes |
|---------------------|--------|-------|
| Unknown `stationId` |        |       |

#### S2 : `GET /v1/train/stations/{stationId}/arrivals`

_Replaces `GET /api/stations/{stationId}/arrivals`_

**Why:**

**Parameters**

| Name      | In (path/query/header) | Type   | Required | Notes |
|-----------|------------------------|--------|----------|-------|
| stationId | path                   | String | Yes      |       |

**Response `200`:** `List<`[`Arrival`](#arrival-train)`>`

**Errors**

| When                       | Status | Notes           |
|----------------------------|--------|-----------------|
| Unknown `stationId`        |        | Currently `404` |
| Valid station, no arrivals |        | Currently `404` |

**Breaking changes vs current**

- Path: `/api/stations/{stationId}/arrivals` → `/v1/train/stations/{stationId}/arrivals`
- Response type: `StationArrival` → [`Arrival`](#arrival-train)

#### M2 : `GET /v1/train/stations/{stationId}/platforms`

**Why:**

**Parameters**

| Name      | In (path/query/header) | Type   | Required | Notes |
|-----------|------------------------|--------|----------|-------|
| stationId | path                   | String | Yes      |       |

**Response `200`:** `List<`[`Platform`](#platform)`>`

**Errors**

| When                | Status | Notes |
|---------------------|--------|-------|
| Unknown `stationId` |        |       |

#### M3 : `GET /v1/train/platforms/{platformId}`

**Why:**

**Parameters**

| Name       | In (path/query/header) | Type   | Required | Notes |
|------------|------------------------|--------|----------|-------|
| platformId | path                   | String | Yes      |       |

**Response `200`:** [`Platform`](#platform)

**Errors**

| When                 | Status | Notes |
|----------------------|--------|-------|
| Unknown `platformId` |        |       |

#### M4 : `GET /v1/train/platforms/{platformId}/arrivals`

**Why:**

**Parameters**

| Name       | In (path/query/header) | Type   | Required | Notes |
|------------|------------------------|--------|----------|-------|
| platformId | path                   | String | Yes      |       |

**Response `200`:** `List<`[`Arrival`](#arrival-train)`>`

**Errors**

| When                        | Status | Notes |
|-----------------------------|--------|-------|
| Unknown `platformId`        |        |       |
| Valid platform, no arrivals |        |       |

#### M5 : `GET /v1/train/locations`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
|      |                        |      |          |       |

**Response `200`:** `List<`[`TrainLocation`](#trainlocation)`>`

**Errors**

| When | Status | Notes |
|------|--------|-------|
|      |        |       |

### 6.3 Services and alerts

#### O1 : `GET /v1/services`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
|      |                        |      |          |       |

**Response `200`:** `List<`[`Service`](#service)`>`

**Errors**

| When | Status | Notes |
|------|--------|-------|
|      |        |       |

#### O2 : `GET /v1/alerts`

**Why:**

**Parameters**

| Name | In (path/query/header) | Type | Required | Notes |
|------|------------------------|------|----------|-------|
|      |                        |      |          |       |

**Response `200`:** `List<`[`Alert`](#alert)`>`

**Errors**

| When | Status | Notes |
|------|--------|-------|
|      |        |       |

## 7. Migration

- **Breaking changes** (roll-up of each endpoint's **Breaking changes vs current** list and the removed endpoints R3–R5):
- **Old paths** (removed immediately, redirected, or deprecated for a period):
- **Docs to update** (`README.md`, `CHANGELOG.md`):

## Open questions

- [x] Do bus and train arrivals share one `Arrival` model? No: each has its own `Arrival`, in separate packages.
- [x] What does T1 (`/runs/{run}`) return now that arrivals and locations have their own endpoints? A `Run`: its coordinates plus its arrivals.
- [ ] Should R2 return a `Direction` model instead of `List<String>`?
