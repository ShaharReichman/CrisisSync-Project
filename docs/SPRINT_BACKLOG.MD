# Sprint Backlog — CrisisSync

## Sprint Goal
Deliver the core sprint scope across the client application, socket communication layer, SLA reporting flow, and engineering documentation while keeping integration smooth and verifiable.

## Scrum Master Role & Responsibilities
* **Impediment Removal:** Identify and resolve technical or setup blockers quickly (such as library dependencies, JDK/compiler alignment, and server connection issues).
* **Flow & Cadence:** Track sprint progress, prevent work-in-progress overload, and keep the team focused on the Sprint Goal.
* **Definition of Done (DoD) Enforcement:** Ensure completed items compile, pass verification, and are properly documented before closing.
* **Team Alignment & Transparency:** Keep client, server, database, and documentation work coordinated with clear status visibility.

## Backlog Items

| ID | Item | Summary | Priority | Status |
| :--- | :--- | :--- | :--- | :--- |
| US-01 | Client-Server Socket Connection | Connect client to server via IP and port and handle connection/disconnect states | High | Done |
| US-02 | Login & Dashboard UI Flow | Transition cleanly from Login screen to Dashboard and update UI safely on JavaFX thread | High | In Progress |
| US-03 | SLA Report Activity Diagram | Create `Activity_SLA_Report.puml` documenting the SLA report generation flow | Medium | In Progress |
| US-04 | Sprint Backlog & Scrum Master Guide | Author `SPRINT_BACKLOG.md` covering sprint items and Scrum Master responsibilities | Medium | In Progress |

## Definition of Done (DoD)
* Code compiles cleanly under the configured JDK and project settings.
* Core end-to-end behavior is tested against a running server.
* Deliverable files (`SPRINT_BACKLOG.md`, `Activity_SLA_Report.puml`) are saved and up to date in the repository.