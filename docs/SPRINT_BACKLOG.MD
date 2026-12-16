# Sprint Backlog — CrisisSync

This plan divides the project work into five weekly sprints. At the end of each
sprint, update every task status to **Done** or **Carried over**.

## Scrum Master Responsibilities

- Remove impediments such as dependency, JDK, database, and server-connection issues.
- Track sprint progress and help the team stay focused on the sprint goal.
- Check that completed work meets the Definition of Done.
- Coordinate client, server, database, and documentation work.

## Sprint Plan

| Sprint | Sprint period | Main path |
| :--- | :--- | :--- |
| Sprint 1 | 20.11–26.11 | Activity diagrams, package structure, and ECB architecture |
| Sprint 2 | 27.11–03.12 | Design patterns, ECB class diagram, and sequence diagrams |
| Sprint 3 | 04.12–10.12 | MySQL setup, OCSF communication, and race-condition prevention |
| Sprint 4 | 11.12–17.12 | JavaFX, OCSF broadcast, four stations, and Task 2 submission |
| Sprint 5 | 18.12–24.12 | Integration testing, reliability checks, and final project handoff |

## Sprint 1 — 20.11–26.11

**Sprint Goal:** Establish the system's main architecture and document its
primary workflows.

| Product Backlog task | Estimate (hours) | Responsible student | End-of-sprint status |
| :--- | ---: | :--- | :--- |
| Create the system Activity diagrams | 5 | Dana Weiss | Done |
| Define the package structure | 3 | Dana Weiss & Shahar Reichman | Done |
| Define the Entity–Control–Boundary roles and package structure | 5 | Shahar Reichman | Done |

## Sprint 2 — 27.11–03.12

**Sprint Goal:** Complete the design documentation needed to guide
implementation.

| Product Backlog task | Estimate (hours) | Responsible student | End-of-sprint status |
| :--- | ---: | :--- | :--- |
| Complete the Design Pattern design | 4 | Dana Weiss | Done |
| Complete the ECB Class Diagram | 5 | Eden Ben Mergi | Done |
| Create the system Sequence diagrams | 5 | Eden Ben Mergi & Shahar Reichman | Done |

## Sprint 3 — 04.12–10.12

**Sprint Goal:** Establish persistent data storage and reliable,
concurrency-safe client-server communication.

| Product Backlog task | Estimate (hours) | Responsible student | End-of-sprint status |
| :--- | ---: | :--- | :--- |
| Set up the MySQL database and required schema | 5 | Nicole Kaplinsky & Dana Weiss & Eden Ben Mergi| Done |
| Develop the OCSF client-server communication | 8 | Eden Ben Mergi | Done |
| Implement and verify race-condition prevention | 6 | Eden Ben Mergi & Dana Weiss | Done |

## Sprint 4 — 11.12–17.12

**Sprint Goal:** Deliver the integrated user interface and synchronized
multi-station workflow, then submit Task 2.

| Product Backlog task | Estimate (hours) | Responsible student | End-of-sprint status |
| :--- | ---: | :--- | :--- |
| Develop the JavaFX user interface | 8 | Nicole Kaplinsky | Done  |
| Implement OCSF broadcast for shared updates | 5 | Nicole Kaplinsky | Done |
| Configure and test four stations | 5 | Everyone | Done |
| Prepare and submit Task 2 | 3 | Everyone | Done |

## Sprint 5 — 18.12–24.12

**Sprint Goal:** Validate the integrated system, address any issues found, and
prepare a clear handoff of the completed project.

| Product Backlog task | Estimate (hours) | Responsible student | End-of-sprint status |
| :--- | ---: | :--- | :--- |
| Run end-to-end tests across the client, server, database, and four stations | 4 | Everyone | Pending |
| Verify simultaneous updates, locking, and broadcast synchronization | 4 | Everyone | Pending |
| Review startup, connection, and database failure handling; document setup steps | 4 | Everyone | Pending |
| Complete final regression review and prepare the project handoff/demo | 4 | Everyone | Pending |

## Definition of Done

- Code compiles with the configured JDK and project settings.
- The sprint's implemented behavior is verified.
- Relevant diagrams and documentation are saved and up to date.
- Each sprint task is marked **Done** or **Carried over** at the end of its sprint.
