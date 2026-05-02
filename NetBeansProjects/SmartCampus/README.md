# Smart Campus — Sensor & Room Management API

A fully RESTful API for the University of Westminster's **Smart Campus** initiative, managing campus Rooms and IoT Sensors. Built with **JAX-RS (Jersey 2.35)** deployed on **Apache Tomcat** as a WAR file. All data is stored in-memory using `ConcurrentHashMap`.

---

## Table of Contents
1. [API Design Overview](#api-design-overview)
2. [Technology Stack](#technology-stack)
3. [Project Structure](#project-structure)
4. [Build & Run Instructions](#build--run-instructions)
5. [Sample curl Commands](#sample-curl-commands)
6. [Report — Question Answers](#report--question-answers)

---

## API Design Overview

The API is versioned at `/api/v1` and manages three primary entities:

| Entity | Path | Description |
|---|---|---|
| Room | `/api/v1/rooms` | Physical campus spaces |
| Sensor | `/api/v1/sensors` | IoT devices deployed in rooms |
| SensorReading | `/api/v1/sensors/{id}/readings` | Time-series measurement history (sub-resource) |

### Resource Hierarchy
```
GET  /api/v1                               → Discovery / HATEOAS index
     /api/v1/rooms                         → Room collection
          /{roomId}                         → Single room
     /api/v1/sensors                        → Sensor collection
          /{sensorId}                       → Single sensor
               /readings                    → Reading history (sub-resource)
                    /{readingId}            → Single reading
```

### Key Design Decisions
- **Versioned base path** `@ApplicationPath("/api/v1")` on `SmartCampus.java`
- **HATEOAS** `_links` objects embedded in every response for navigation
- **ConcurrentHashMap** in `DataStore` singleton for thread-safe in-memory storage
- **Sub-resource locator** pattern in `SensorResource` delegates reading management to `SensorReadingResource`
- **Four custom exception mappers** ensure zero raw stack traces ever reach the client

---

## Technology Stack

- **Language:** Java 17
- **JAX-RS Implementation:** Jersey 2.35
- **Server:** Apache Tomcat 10.x (WAR deployment)
- **JSON:** Jackson (via `jersey-media-json-jackson`)
- **Build:** Maven 3.6+
- **Data Storage:** `ConcurrentHashMap` / `ArrayList` (no database)

---

## Project Structure

```
SmartCampus/
├── pom.xml
└── src/main/java/com/yujala/
    ├── smartcampus/
    │   └── SmartCampusApplication.java     ← @ApplicationPath("/api/v1")
    ├── model/
    │   ├── Room.java
    │   ├── Sensor.java
    │   ├── SensorReading.java
    │   ├── ErrorResponse.java
    │   └── DataStore.java                  ← Singleton in-memory store
    ├── resource/
    │   ├── DiscoveryResource.java          ← GET /api/v1
    │   ├── RoomResource.java               ← /api/v1/rooms
    │   ├── SensorResource.java             ← /api/v1/sensors
    │   └── SensorReadingResource.java      ← sub-resource /readings
    ├── exception/
    │   ├── RoomNotEmptyException.java
    │   ├── RoomNotEmptyExceptionMapper.java
    │   ├── LinkedResourceNotFoundException.java
    │   ├── LinkedResourceNotFoundExceptionMapper.java
    │   ├── SensorUnavailableException.java
    │   ├── SensorUnavailableExceptionMapper.java
    │   └── GlobalExceptionMapper.java
    └── filter/
        └── LoggingFilter.java
```

---

## Build & Run Instructions

### Prerequisites
- Java 17 JDK
- Maven 3.6+
- Apache Tomcat 10.x

### Steps

**1. Clone the repository**
```bash
git clone https://github.com/<your-username>/SmartCampus.git
cd SmartCampus
```

**2. Build the WAR file**
```bash
mvn clean package
```
The WAR is produced at `target/SmartCampus.war`.

**3. Deploy to Tomcat**

Option A — Copy to Tomcat webapps folder:
```bash
cp target/SmartCampus.war /path/to/tomcat/webapps/
```
Then start Tomcat:
```bash
/path/to/tomcat/bin/startup.sh        # macOS / Linux
/path/to/tomcat/bin/startup.bat       # Windows
```

Option B — Use the Tomcat Manager at `http://localhost:8080/manager` → Deploy WAR.

**4. Verify the server is running**
```bash
curl http://localhost:8080/SmartCampus/api/v1
```
Expected: JSON response with API metadata and `_links`.

---

## Sample curl Commands

> **Base URL:** `http://localhost:8080/SmartCampus/api/v1`

### 1. Discovery Endpoint
```bash
curl -X GET http://localhost:8080/SmartCampus/api/v1
```

### 2. Get All Rooms
```bash
curl -X GET http://localhost:8080/SmartCampus/api/v1/rooms
```

### 3. Create a New Room
```bash
curl -X POST http://localhost:8080/SmartCampus/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"CS-201","name":"Computer Science Seminar Room","capacity":35}'
```

### 4. Get a Specific Room
```bash
curl -X GET http://localhost:8080/SmartCampus/api/v1/rooms/LIB-301
```

### 5. Attempt to Delete a Room with Sensors (triggers 409 Conflict)
```bash
curl -X DELETE http://localhost:8080/SmartCampus/api/v1/rooms/LIB-301
```

### 6. Create a New Sensor (linked to existing room)
```bash
curl -X POST http://localhost:8080/SmartCampus/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"LIGHT-001","type":"Lighting","status":"ACTIVE","currentValue":0.0,"roomId":"CS-201"}'
```

### 7. List Sensors Filtered by Type
```bash
curl -X GET "http://localhost:8080/SmartCampus/api/v1/sensors?type=Temperature"
```

### 8. Post a Sensor Reading (updates currentValue on parent sensor)
```bash
curl -X POST http://localhost:8080/SmartCampus/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":24.3}'
```

### 9. Get All Readings for a Sensor
```bash
curl -X GET http://localhost:8080/SmartCampus/api/v1/sensors/TEMP-001/readings
```

### 10. Attempt Reading on MAINTENANCE Sensor (triggers 403 Forbidden)
```bash
curl -X POST http://localhost:8080/SmartCampus/api/v1/sensors/OCC-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":8.0}'
```

### 11. Create Sensor with Non-Existent roomId (triggers 422 Unprocessable Entity)
```bash
curl -X POST http://localhost:8080/SmartCampus/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"BAD-001","type":"CO2","status":"ACTIVE","currentValue":0.0,"roomId":"DOES-NOT-EXIST"}'
```

---

## Report — Question Answers

### Part 1.1 — JAX-RS Resource Lifecycle & In-Memory Data Management

By default, JAX-RS creates a **brand-new instance** of each resource class for **every incoming HTTP request** (per-request scope). This is the JAX-RS specification default, and Jersey follows it. The rationale is thread safety: if a resource class holds instance fields, two concurrent requests each get their own object, so those fields are never shared between threads.

This has a direct consequence for managing in-memory data. If sensor and room data were stored as instance fields inside `RoomResource` or `SensorResource`, they would be destroyed at the end of each request — every client would see an empty store. To persist state across requests, all shared data must live **outside** the resource lifecycle in a static singleton, which is exactly what `DataStore.java` provides.

Furthermore, because multiple requests can arrive simultaneously from different threads, the singleton's collections must be **thread-safe**. This project uses `ConcurrentHashMap` throughout `DataStore`, which provides lock-free concurrent reads and fine-grained segment locking on writes. This prevents race conditions such as two threads simultaneously inserting a sensor with the same ID, which could otherwise corrupt the data structure or cause a lost update.

---

### Part 1.2 — HATEOAS and Hypermedia

HATEOAS (Hypermedia As The Engine Of Application State) means that every API response includes `_links` objects that tell the client what actions are available next — rather than the client needing to construct URLs from external documentation.

For example, the response from `POST /api/v1/sensors` includes:
```json
"_links": {
  "self": "/api/v1/sensors/TEMP-001",
  "readings": "/api/v1/sensors/TEMP-001/readings",
  "room": "/api/v1/rooms/LIB-301"
}
```

This benefits client developers in several ways. First, clients can **navigate the API dynamically** without hardcoding URL patterns — if the server restructures a path, clients following links automatically adapt. Second, it reduces onboarding time because the response itself is self-documenting. Third, it models the API after the web itself: just as a browser follows hyperlinks without a manual, an API client follows `_links` without needing to read a separate specification. This is considered an advanced RESTful design hallmark because it decouples clients from server implementation details and enables the API to evolve independently.

---

### Part 2.1 — Returning IDs vs Full Room Objects in List Responses

Returning only **IDs** in a list response minimises payload size and is fast to serialise on the server. However, it forces the client to make one additional `GET /{roomId}` request for each room to get usable data. For a campus with 500 rooms, this means 501 HTTP round-trips to render a dashboard — the classic **N+1 problem**, which is extremely inefficient on high-latency networks.

Returning **full room objects** increases the payload size per response, but allows the client to render a complete, usable interface from a single request. For typical use cases — a facilities manager viewing all rooms at once — this is the correct trade-off.

A pragmatic middle ground (used in this implementation) is returning a **summary representation**: all fields except the nested sensor details, with a `_links.sensors` pointer for clients that need to drill down. This balances bandwidth efficiency with client usability.

---

### Part 2.2 — Is DELETE Idempotent in This Implementation?

Yes, `DELETE` is **idempotent** in this implementation. According to RFC 7231, an HTTP method is idempotent if making the same request multiple times produces the same server state as making it once.

In `RoomResource.deleteRoom()`:
- **First call** on a room with no sensors: the room is found, removed from the map, and `204 No Content` is returned.
- **Second call** on the same room ID: `store.getRooms().get(roomId)` returns `null`. The code immediately returns `204 No Content` — it does **not** throw a 404.

The server state is identical after both calls: the room is absent. This is intentional. Returning `404` on the second call would make DELETE non-idempotent from a practical standpoint — a client retrying after a network timeout would receive a different status code and might incorrectly treat the retry as a failure. Consistent `204` responses make DELETE safe to retry, which is essential for reliable distributed systems.

---

### Part 3.1 — @Consumes and Content-Type Mismatch Consequences

`@Consumes(MediaType.APPLICATION_JSON)` declares a **contract**: this endpoint only accepts request bodies with `Content-Type: application/json`. If a client sends `Content-Type: text/plain` or `Content-Type: application/xml`, JAX-RS cannot find a resource method that matches both the path and the media type, and automatically responds with **HTTP 415 Unsupported Media Type** — before the method body executes at all.

This is enforced by the JAX-RS runtime during the request-matching phase. The technical consequence is that the Jackson message body reader is never invoked, no deserialisation is attempted, and no application code runs. The client receives a clear, standards-compliant error code that precisely identifies the problem: the content format, not the URL, is wrong. This protects the server from attempting to parse malformed or incompatible data.

---

### Part 3.2 — @QueryParam vs Path-Based Filtering

Using `@QueryParam("type")` (e.g., `/api/v1/sensors?type=CO2`) is superior to path-based filtering (e.g., `/api/v1/sensors/type/CO2`) for several reasons:

**Semantic correctness:** REST paths identify *resources* — uniquely addressable things. `/sensors/CO2` implies there is a resource *called* "CO2", which is misleading. A query parameter correctly expresses that we are filtering a collection, not navigating to a resource.

**Optional by nature:** Query parameters are inherently optional. The same endpoint `GET /sensors` works with or without `?type=...`, returning all sensors or filtered results respectively. A path segment is structurally required if present, forcing two separate endpoint definitions for the same logical operation.

**Composability:** Multiple filters compose naturally: `?type=CO2&status=ACTIVE`. Adding the same logic to path segments creates ambiguous, deeply-nested URLs that are difficult to parse and document.

**Caching semantics:** HTTP caching treats the full URL (path + query) as the cache key. Query parameters are understood by cache layers as modifiers of a collection resource. Path-based filters would create misleading cache entries, implying different resources instead of different views of the same collection.

---

### Part 4.1 — Architectural Benefits of the Sub-Resource Locator Pattern

The Sub-Resource Locator pattern in `SensorResource` delegates all paths under `/{sensorId}/readings` to a dedicated `SensorReadingResource` class via a method that has `@Path` but **no HTTP verb annotation**:

```java
@Path("/{sensorId}/readings")
public SensorReadingResource getReadingsResource(@PathParam("sensorId") String sensorId) {
    return new SensorReadingResource(sensorId);
}
```

The key architectural benefits are:

**Single Responsibility:** `SensorResource` handles sensor CRUD exclusively. `SensorReadingResource` handles reading history exclusively. Each class is focused, small, and easy to understand.

**Manageable complexity at scale:** Without this pattern, a large API would need to define every nested path (`sensors/{id}/readings`, `sensors/{id}/readings/{rid}`) in one massive controller class. This becomes unmaintainable as the API grows. Sub-resources allow the hierarchy to grow organically without bloating any single file.

**Independent testability:** Each resource class can be unit tested in complete isolation. `SensorReadingResource` can be instantiated directly with a `sensorId` and tested without involving the parent routing at all.

**Encapsulation of context:** The `sensorId` is passed via the constructor, so `SensorReadingResource` always knows its operational context without needing to redeclare path parameters on every method.

---

### Part 5.2 — Why HTTP 422 Is More Semantically Accurate Than 404

When a client POSTs a new sensor with a `roomId` that does not exist in the system, the request is **syntactically valid**: the JSON parses correctly, all required fields are present, and the endpoint `/api/v1/sensors` itself exists and is reachable.

HTTP `404 Not Found` means the **requested URL was not found on the server**. Using 404 here would be misleading — the URL `/api/v1/sensors` absolutely exists. The client would not know whether to change their URL or their request body.

HTTP `422 Unprocessable Entity` signals: *"The server understands the content type, the request is well-formed, but it cannot process the contained instructions due to semantic errors."* This is precisely the situation: the JSON is structurally correct, but the *value* of `roomId` refers to a resource that doesn't exist — a **semantic/business logic violation**.

From the client's perspective, 422 gives an unambiguous signal: *fix the content of your request body, specifically the `roomId` field*. This makes the API self-documenting and reduces debugging time for client developers.

---

### Part 5.4 — Cybersecurity Risks of Exposing Stack Traces

Exposing raw Java stack traces to external API consumers creates serious security vulnerabilities:

**1. Technology fingerprinting:** Stack traces reveal the exact framework (`jersey-server`), library versions, and even package names (`com.yujala.resource.SensorResource`). Attackers can cross-reference these against public vulnerability databases (CVE/NVD) to find known exploits for those specific versions.

**2. Internal architecture disclosure:** Class names, method signatures, and package hierarchies reveal the application's internal structure. An attacker learns which classes handle which operations, enabling targeted injection or traversal attacks.

**3. File system path exposure:** Stack traces often include absolute file paths (e.g., `/home/deploy/SmartCampus/...`), revealing server directory structures that aid further exploitation.

**4. Logic flow mapping:** The sequence of stack frames shows the exact code execution path that caused the failure. Attackers can craft specific inputs to deliberately trigger exceptions and study the resulting traces to map logic vulnerabilities.

The `GlobalExceptionMapper` in this project resolves this entirely: the full stack trace is logged **server-side only** via `java.util.logging.Logger`, while the client receives a generic `500 Internal Server Error` message with no internal details.

---

### Part 5.5 — Why Filters Are Superior to Inline Logger Calls

Using a JAX-RS filter (`LoggingFilter.java`) that implements both `ContainerRequestFilter` and `ContainerResponseFilter` is architecturally superior to inserting `Logger.info()` calls inside every resource method for these reasons:

**Single Point of Maintenance:** All logging logic lives in one class. Changing the log format, log level, or adding a correlation ID requires editing one file, not every resource method across the codebase.

**Guaranteed Universal Coverage:** Filters execute for *every* request, including those that never reach a resource method (e.g., 404 Not Found, 415 Unsupported Media Type). Inline logging would miss these entirely.

**No Code Duplication:** Adding logging to 15 resource methods manually violates the DRY (Don't Repeat Yourself) principle and introduces inconsistency. One developer might forget to add a log line, leaving blind spots in observability.

**Separation of Concerns:** Resource methods should contain business logic only. Infrastructure concerns — logging, authentication, CORS headers, rate limiting — are cross-cutting concerns that belong in filters, following Aspect-Oriented Programming principles.

**Testability:** Resource methods can be unit-tested cleanly without logging side effects. The logging filter itself can be tested independently.
