# CrisisSync — Architecture (Assignment 2)

Course 61756 — Engineering Methods for Software Systems Development, Braude College, 2026-2027

GitHub repository: https://github.com/ShaharReichman/CrisisSync-Project

---

## 1. Group Details and Responsibilities

**Group Number:** 05

| Full name | Student ID | College email | Scrum role | Area of responsibility |
| :--- | :--- | :--- | :--- | :--- |
| Dana Weiss | 208103903 | dana.weiss@e.braude.ac.il | Product Owner | Communication (OCSF client-server infrastructure and live broadcast) |
| Nicole Kaplinsky | 322469685 | Nicole.Kaplinsky@e.braude.ac.il | Scrum Master | Client user interface (JavaFX screens and client-side controllers) |
| Eden Chen Ben Mergi | 318568276 | eden.chen.ben.mergi@e.braude.ac.il | Team member | Server, concurrency control, and database (MySQL, DAO layer, race-condition prevention) |
| Shahar Reichman | 318400801 | shahar.reichman@e.braude.ac.il | Team member | Architecture, UML model (Visual Paradigm), and testing |

---

## 2. System Architecture Overview

CrisisSync is a desktop client-server system built in Java (BellSoft Liberica
Full JDK 25 LTS, including JavaFX). Clients communicate with one central server
over TCP/IP using OCSF. Only the server accesses the MySQL database.

The project is a Maven multi-module build:

| Module | Contents | Depends on |
| :--- | :--- | :--- |
| `braude-ocsf-plus` | Reusable communication framework: OCSF base classes (`AbstractServer`, `AbstractClient`, `ConnectionToClient`) and an enhanced layer (`EnhancedServer`, `EnhancedClient`, `MessageEnvelope`, `ClientSessionManager`) | — |
| `crisissync-common` | Shared packages `common.entity` (Equipment, Resource, ResourceStatus, EquipmentType, StatusUpdate, ReservationResult) and `common.protocol` (ActionType, PushType) | — |
| `crisissync-server` | `server.boundary` (JavaFX server monitor), `server.control` (request handling, concurrency control), `server.dao` (JDBC access to MySQL) | braude-ocsf-plus, crisissync-common, MySQL Connector/J |
| `crisissync-client` | `client.boundary` (JavaFX screens), `client.control` (client-side controllers) | braude-ocsf-plus, crisissync-common |

The MySQL driver is a dependency of the server module only, so a client cannot
reach the database directly.

### ECB layering in the prototype

| Layer | Client side | Server side |
| :--- | :--- | :--- |
| `<<boundary>>` | `ClientMain`, `ClientLauncher`, `LoginView`, `LogisticsView` | `ServerMain`, `ServerLauncher`, `ServerMonitorView` |
| `<<control>>` | `ClientAuthController`, `ClientResourceController`, `TaskListener` | `CrisisSyncServer`, `ResourceController`, `ServerEventListener`, `ResourceDAO`, `TransactionManager`, `DatabaseConfig` |
| `<<entity>>` | `common.entity.*` (shared) | `common.entity.*` (shared) |

Boundary classes call only control classes. Control classes never reference
JavaFX or boundary classes; they notify the screens through abstract listener
classes (see section 4).

### Message flow

1. The client sends a `MessageEnvelope` request with an `ActionType`
   (`GET_RESOURCES` or `UPDATE_EQUIPMENT`).
2. `CrisisSyncServer` routes the request to a registered handler, which calls
   `ResourceController`, which uses `ResourceDAO` inside a transaction.
3. The server returns an `OK` or `CONFLICT` response to the requesting client.
4. After every successful update, the server pushes a `RESOURCES_UPDATED`
   message with the full equipment list to all connected clients
   (`sendToAllClients(...)`, inherited by `CrisisSyncServer` from OCSF `AbstractServer`).
   Every client screen refreshes automatically, without polling.

### Running the prototype (4 stations)

1. On the server computer, create the schema in MySQL Workbench by running
   `db/schema.sql` (database `crisissync_proto`, table `Equipment`).
2. Run `java -jar G05_Prototype_Server.jar`, enter the MySQL password and port
   (default 5555), and click **Start Server**. The monitor shows the server IP.
3. On each of the three client computers, run `java -jar G05_Prototype_Client.jar`
   and enter the server IP and port on the login screen. No address is
   hard-coded in the client.

---

## 3. UML Diagrams

### 3.1 Activity Diagram — Process 1: Reserve Resource Bundle for Task

![Activity diagram - resource reservation](diagrams/activity_process1_reservation.png)

### 3.2 Activity Diagram — Process 2: Generate and View SLA Report

![Activity diagram - SLA report](diagrams/activity_process2_sla_report.png)

### 3.3 ECB Class Diagram

![ECB class diagram](diagrams/ECB_Class_Diagram.png)

### 3.4 Sequence Diagram 1 — Reserve Resource Bundle (incl. Race Condition, Cancellation, Completion)

![Sequence diagram 1 - reservation](diagrams/sequence1_reservation.png)

### 3.5 Sequence Diagram 2 — Generate and View SLA Reports

![Sequence diagram 2 - SLA report](diagrams/sequence_process2_sla_report.png)

### 3.6 Package Diagram

![Package diagram](diagrams/package_diagram.png)

PlantUML sources (`.puml`) and PNG images of all diagrams are in the `diagrams/` folder. The full
Visual Paradigm 18.1 model is `G05_Assignment2.vpp`.

---

## 4. Design Patterns

### Strategy — automatic resource allocation

**Requirement served:** the project story requires automatic allocation of a
resource bundle by a chosen criterion (for example, the nearest available
resources), and says it must be possible to add new criteria in the future
(FR-06, FR-07).

**Where it is in the model:** `ReservationController` holds a reference to the
abstract class `AllocationStrategy`, which declares
`rankCandidates(candidates, target)`. `NearestAvailableStrategy` is the first
concrete strategy. `autoAllocate(taskId, criterion, dispatcherId)` selects the
strategy that matches the criterion and uses its ranking to choose resources
and, after a conflict, the next-best alternative (up to 2 attempts).

**Why:** a new criterion (for example, lowest cost or least-used resource) is
added as a new subclass of `AllocationStrategy`, without changing
`ReservationController` (Open/Closed principle).

### Factory Method — reports

**Requirement served:** the story says more reports of a similar kind are
expected, and adding a new report must require minimal development work.

**Where it is in the model:** `ReportController` asks `ReportGeneratorFactory`
for a generator with `createGenerator(type)`. The factory returns a subclass of
the abstract `ReportGenerator` (`SLAReportGenerator`,
`UtilizationReportGenerator`), and `ReportController` calls only
`generate(month)`. A new report needs one new generator subclass and one new
`ReportType` value.

### Observer — live screen updates (implemented in the prototype)

**Requirement served:** every change must be pushed from the server to all
relevant stations immediately, without polling, while keeping the control layer
independent of JavaFX.

**Where it is in the code:**
- Client: `LogisticsView` extends the abstract class `TaskListener`
  (`refreshBoard(StatusUpdate)`). `ClientResourceController` registers for
  `RESOURCES_UPDATED` pushes and calls `listener.refreshBoard(...)`; the view
  updates the table on the JavaFX thread with `Platform.runLater`.
- Server: `ServerMonitorView` extends the abstract class `ServerEventListener`
  (`showClientStatus`, `appendLog`). `CrisisSyncServer` notifies it about
  connections, disconnections, and every read, write, and conflict.

In both cases the control class depends only on the abstract listener, so the
dependency points from boundary to control and the package structure has no
cycles.

---

## 5. Race-Condition Prevention

### Mechanism: pessimistic locking with a JDBC transaction (option B)

All equipment updates are handled on the server by
`ResourceController.updateEquipment(...)`. Each request gets its own JDBC
connection and runs this transaction:

1. **Begin transaction:** `TransactionManager.beginTransaction()` calls
   `connection.setAutoCommit(false)`.
2. **Lock the row:** `ResourceDAO.lockResource(id)` runs
   `SELECT ... FROM Equipment WHERE equipment_id = ? FOR UPDATE`.
   MySQL (InnoDB) gives this transaction an exclusive row lock. Any other
   transaction that tries to lock the same row waits on this line until the
   first transaction ends.
3. **Check:** if the request asks for `Reserved` and the locked row is no
   longer `Available`, the server calls `rollback()` and returns a
   `ReservationResult` with `success = false`. The client receives a
   `CONFLICT` response and shows a red conflict message.
4. **Update and commit:** otherwise `ResourceDAO.updateResource(...)` runs
   `UPDATE Equipment SET status = ?, current_station_id = ?,
   last_status_update = NOW(), version = version + 1 WHERE equipment_id = ?`,
   and `commit()` releases the lock.
5. **Broadcast:** after the commit, the server pushes `RESOURCES_UPDATED` to all
   connected clients, so all screens show the state stored in MySQL.

Any SQL or runtime error also triggers `rollback()`, so a failed request never
leaves a partial update. All queries use `PreparedStatement`.

### Why the race is prevented

The OCSF server handles each client on its own thread, so simultaneous requests
really do run in parallel. The serialization point is the database row lock,
not Java code: the second and third requests for the same item wait for the
first transaction to commit. When they continue, they read the committed status
`Reserved`, fail the availability check, and roll back. Exactly one client wins.
The `version` column is incremented on every successful update and is shown in
the client table, so the change is visible in MySQL Workbench.

### Live demonstration (4 computers)

1. Three clients show item 101 as `Available`.
2. All three choose `Reserved` with different stations (2, 3, 4) and click
   **Update / Reserve Equipment** at the same time.
3. Result: one client shows a green success message; the other two show a
   conflict message. All three tables refresh to the same state, and the server
   log records `WON the lock` for the winner and `BLOCKED (conflict)` for the
   other two. `SELECT * FROM Equipment` in MySQL Workbench confirms the stored
   state.