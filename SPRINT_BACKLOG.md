# Sprint Backlog — CrisisSync

**Group Number:** 05

**Team Members:**

| Full name | Student ID | College email |
| :--- | :--- | :--- |
| Eden Chen Ben Mergi | 318568276 | eden.chen.ben.mergi@e.braude.ac.il |
| Nicole Kaplinsky | 322469685 | nicole.kaplinsky@e.braude.ac.il |
| Dana Weiss | 208103903 | dana.weiss@e.braude.ac.il |
| Shahar Reichman | 318400801 | shahar.reichman@e.braude.ac.il |

This plan divides the project work into five weekly sprints. At the end of each
sprint, every task status is updated to **Done** or **Carried over**.

## Scrum Roles

| Role | Team member | Responsibility |
| :--- | :--- | :--- |
| Product Owner | Dana Weiss | Owns the Product Backlog, sets task priorities according to REQUIREMENTS.md and the project story, and accepts completed work. |
| Scrum Master | Nicole Kaplinsky | Runs the sprint process, tracks progress, removes impediments, and checks that work meets the Definition of Done. |

### Scrum Master Responsibilities

- Remove impediments such as dependency, JDK, database, and server-connection issues.
- Track sprint progress and help the team stay focused on the sprint goal.
- Check that completed work meets the Definition of Done.
- Coordinate client, server, database, and documentation work.

## Areas of Responsibility

| Team member | Area of responsibility |
| :--- | :--- |
| Eden Chen Ben Mergi | Server, concurrency control, and database (MySQL, DAO layer, race-condition prevention) |
| Dana Weiss | Communication (OCSF client-server infrastructure and live broadcast) |
| Nicole Kaplinsky | Client user interface (JavaFX screens and client-side controllers) |
| Shahar Reichman | Architecture, UML model (Visual Paradigm), and testing |

## Product Backlog

All development tasks from the design stage until the final submission
(Assignment 3), derived from the use cases and requirements in REQUIREMENTS.md
and the CrisisSync project story. "Related requirements" uses the IDs from the
Requirements Traceability Matrix in REQUIREMENTS.md. Items that are not yet done are
owned according to each member's area of responsibility; completed items show who
did the work, as recorded in the sprint tables.

| ID | Product Backlog item | Related requirements | Priority | Estimate (hours) | Owner | Status |
| :--- | :--- | :--- | :--- | ---: | :--- | :--- |
| PB-01 | Activity diagrams (resource reservation, SLA report) | FR-01–FR-14 | High | 5 | Dana Weiss | Done |
| PB-02 | Package diagram and layered ECB architecture | — | High | 8 | Shahar Reichman & Dana Weiss | Done |
| PB-03 | ECB class diagram with design patterns (Strategy, Factory Method, Observer) | FR-06, FR-11–FR-13 | High | 9 | Eden Chen Ben Mergi & Dana Weiss | Done |
| PB-04 | Sequence diagrams (reservation incl. race condition, SLA report) | FR-01–FR-14, NFR-05 | High | 5 | Eden Chen Ben Mergi & Shahar Reichman | Done |
| PB-05 | MySQL prototype schema (Equipment table with version column) | FR-03 | High | 5 | Nicole Kaplinsky & Dana Weiss & Eden Chen Ben Mergi | Done |
| PB-06 | OCSF client-server communication with dynamic IP and port | — | High | 8 | Eden Chen Ben Mergi | Done |
| PB-07 | Race-condition prevention (pessimistic locking, SELECT ... FOR UPDATE) | FR-03, NFR-05, AT-14 | High | 6 | Eden Chen Ben Mergi & Dana Weiss | Done |
| PB-08 | JavaFX client (equipment table, update/reserve, success/conflict feedback) | FR-05, NFR-07 | High | 8 | Nicole Kaplinsky | Done |
| PB-09 | Live broadcast of updates to all connected clients | FR-05 | High | 5 | Nicole Kaplinsky | Done |
| PB-10 | JavaFX server monitor (connected clients, audit and concurrency log) | — | Medium | 4 | Dana Weiss | Done |
| PB-11 | Four-station prototype test and Assignment 2 submission | NFR-05, AT-14 | High | 8 | Everyone | Done |
| PB-12 | Full database schema with ORM mapping (users, personnel, equipment, incidents, tasks, settlements, audit log, reports) | — | High | 10 | Eden Chen Ben Mergi | To Do |
| PB-13 | Secure communication (TLS), user login with bcrypt password hashing, and server-side role authorization | NFR-03, NFR-04, FR-08, FR-14 | High | 8 | Dana Weiss | To Do |
| PB-14 | User and permission management screens (System Administrator) | NFR-03 | Medium | 5 | Nicole Kaplinsky | To Do |
| PB-15 | Data loading utility (users, personnel, equipment from SQL/JSON/CSV), also used for test and demo data | — | Medium | 5 | Shahar Reichman | To Do |
| PB-16 | Open, cancel, and close incidents, with live incident updates to all stations | FR-12 | High | 6 | Dana Weiss | To Do |
| PB-17 | Task trees: create tasks, define predecessors, DAG cycle check | FR-10 | High | 8 | Eden Chen Ben Mergi | To Do |
| PB-18 | Task state machine (Blocked, Ready, Active, Completed, Cancelled) | FR-01, FR-04, FR-10 | High | 6 | Eden Chen Ben Mergi | To Do |
| PB-19 | Manual reservation of a full resource bundle in one locked transaction | FR-01–FR-05, NFR-01, NFR-05 | High | 8 | Eden Chen Ben Mergi | To Do |
| PB-20 | Automatic allocation by criterion (Strategy) with up to 2 alternative attempts | FR-06, FR-07 | High | 10 | Eden Chen Ben Mergi | To Do |
| PB-21 | Task completion by the assigned Field Commander, resource release, and push of dependent-task updates | FR-08–FR-10, NFR-04 | High | 6 | Dana Weiss | To Do |
| PB-22 | Task cancellation with cascade to dependent tasks, confirmation, and notifications | — | Medium | 6 | Dana Weiss | To Do |
| PB-23 | Equipment fault reporting and replacement during an active task, with notifications | — | Medium | 5 | Dana Weiss | To Do |
| PB-24 | Logistics screens: equipment maintenance status, station transfer, personnel availability | — | Medium | 5 | Nicole Kaplinsky | To Do |
| PB-25 | Field crew screens: shift start/readiness and assigned task view | — | Medium | 4 | Nicole Kaplinsky | To Do |
| PB-26 | Real-time incident status screen (server push, progress, overdue tasks) | FR-05, NFR-07 | High | 10 | Nicole Kaplinsky | To Do |
| PB-27 | Separate JavaFX screens for Dispatcher, Field Commander, Field Crew, Logistics Officer, Administrator | NFR-07 | High | 12 | Nicole Kaplinsky | To Do |
| PB-28 | Incident closing with cost calculation and settlement adapter (external system stub, approve or reject) | — | Medium | 6 | Dana Weiss | To Do |
| PB-29 | Audit log and read-only incident history with filters | — | Medium | 6 | Eden Chen Ben Mergi | To Do |
| PB-30 | Monthly SLA report: scheduled generation, calculation, on-demand past month, access control | FR-11–FR-14, NFR-02, NFR-06 | High | 8 | Shahar Reichman | To Do |
| PB-31 | Resource utilization report with graphical display (Factory Method) | — | Medium | 6 | Shahar Reichman | To Do |
| PB-32 | Acceptance tests AT-01 to AT-15, including load, concurrency, and regression testing | AT-01–AT-15 | High | 10 | Shahar Reichman | To Do |
| PB-33 | Update UML model and ARCHITECTURE.md for the final system; Assignment 3 submission | — | High | 6 | Shahar Reichman | To Do |

## Sprint Plan

| Sprint | Sprint period | Main path |
| :--- | :--- | :--- |
| Sprint 1 | 25.11–29.11 | Activity diagrams, package structure, and ECB architecture |
| Sprint 2 | 30.11–04.12 | Design patterns, ECB class diagram, and sequence diagrams |
| Sprint 3 | 05.12–08.12 | MySQL setup, OCSF communication, and race-condition prevention |
| Sprint 4 | 09.12–12.12 | JavaFX, OCSF broadcast, four stations, and Task 2 submission |
| Sprint 5 | 13.12–17.12 | Integration testing, ECB alignment of code and model, final UML model, and Task 2 submission |

## Sprint 1 — 25.11–29.11

**Sprint Goal:** Establish the system's main architecture and document its
primary workflows.

| Product Backlog task | Estimate (hours) | Responsible student | End-of-sprint status |
| :--- | ---: | :--- | :--- |
| PB-01 Create the system Activity diagrams | 5 | Dana Weiss | Done |
| PB-02 Define the package structure | 3 | Dana Weiss & Shahar Reichman | Done |
| PB-02 Define the Entity–Control–Boundary roles and package structure | 5 | Shahar Reichman | Done |

## Sprint 2 — 30.11–04.12

**Sprint Goal:** Complete the design documentation needed to guide
implementation.

| Product Backlog task | Estimate (hours) | Responsible student | End-of-sprint status |
| :--- | ---: | :--- | :--- |
| PB-03 Complete the Design Pattern design | 4 | Dana Weiss | Done |
| PB-03 Complete the ECB Class Diagram | 5 | Eden Chen Ben Mergi | Done |
| PB-04 Create the system Sequence diagrams | 5 | Eden Chen Ben Mergi & Shahar Reichman | Done |

## Sprint 3 — 05.12–08.12

**Sprint Goal:** Establish persistent data storage and reliable,
concurrency-safe client-server communication.

| Product Backlog task | Estimate (hours) | Responsible student | End-of-sprint status |
| :--- | ---: | :--- | :--- |
| PB-05 Set up the MySQL database and required schema | 5 | Nicole Kaplinsky & Dana Weiss & Eden Chen Ben Mergi | Done |
| PB-06 Develop the OCSF client-server communication | 8 | Eden Chen Ben Mergi | Done |
| PB-07 Implement and verify race-condition prevention | 6 | Eden Chen Ben Mergi & Dana Weiss | Done |

## Sprint 4 — 09.12–12.12

**Sprint Goal:** Deliver the integrated user interface and synchronized
multi-station workflow, then submit Task 2.

| Product Backlog task | Estimate (hours) | Responsible student | End-of-sprint status |
| :--- | ---: | :--- | :--- |
| PB-08 Develop the JavaFX user interface | 8 | Nicole Kaplinsky | Done |
| PB-09 Implement OCSF broadcast for shared updates | 5 | Nicole Kaplinsky | Done |
| PB-11 Configure and test four stations | 5 | Everyone | Done |
| PB-11 Prepare and submit Task 2 | 3 | Everyone | Carried over |

## Sprint 5 — 13.12–17.12

**Sprint Goal:** Validate the integrated system, align the code and the UML model,
and submit Task 2.

| Product Backlog task | Estimate (hours) | Responsible student | End-of-sprint status |
| :--- | ---: | :--- | :--- |
| PB-10 Develop the JavaFX server monitor and the server startup dialog (SQL password and port) | 5 | Dana Weiss & Nicole Kaplinsky | Done |
| PB-11 End-to-end and concurrency testing (updates, locking, live broadcast) | 8 | Everyone | Done |
| PB-08 Align the code with the ECB rules and document the code | 6 | Dana Weiss & Nicole Kaplinsky | Done |
| PB-01–PB-04 Finalize the UML model and merge all diagrams into G05_Assignment2.vpp | 6 | Shahar Reichman & Dana Weiss | Done |
| PB-11 Organize the repository, build the JARs, and submit Task 2 | 4 | Everyone | Done |

## Definition of Done

- Code compiles with the configured JDK and project settings.
- The sprint's implemented behavior is verified.
- Relevant diagrams and documentation are saved and up to date.
- Each sprint task is marked **Done** or **Carried over** at the end of its sprint.