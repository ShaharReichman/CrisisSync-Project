# CrisisSync – Assignment 1
## Requirements Specification and Acceptance Tests

### Group Information

**Group Number:** 05

**Team Members:**
- Name: Eden Chen Ben Mergi | Student ID: 318568276 | Academic Email: eden.chen.ben.mergi@e.braude.ac.il
- Name: Nicole Kaplinsky | Student ID: 322469685 | Academic Email: nicole.kaplinsky@e.braude.ac.il
- Name: Dana Weiss | Student ID: 208103903 | Academic Email: dana.weiss@e.braude.ac.il
- Name: Shahar Reichman | Student ID: 318400801 | Academic Email: shahar.reichman@e.braude.ac.il

---

# 1. Functional Requirements (FR)

## 1.1 Resource Bundle Reservation and Task Completion

**FR-01 – Task Eligibility**

The system shall allow a Dispatcher to reserve resources only for tasks in the Ready state.

**FR-02 – Resource Bundle Validation**

The system shall verify that the selected resource bundle satisfies all required personnel roles and equipment types, includes exactly one Field Commander, and contains only available resources.

**FR-03 – Atomic Resource Reservation**

The system shall reserve the complete resource bundle in a single SQL transaction. If any required resource cannot be reserved, the system shall roll back the entire transaction without reserving any part of the bundle.

**FR-04 – Automatic Resource Allocation**

The system shall allow a Dispatcher to request automatic allocation of a complete resource bundle according to a selected allocation criterion, such as geographic proximity to the incident location.

**FR-05 – Allocation Conflict Recovery**

When an automatic allocation encounters a concurrent resource conflict, the system shall attempt up to two alternative allocations without requiring the Dispatcher to submit another request. If no valid alternative is available, the allocation shall fail.

**FR-06 – Task Activation**

The system shall change a task's state from Ready to Active only after its entire required resource bundle has been successfully reserved.

**FR-07 – Authorized Task Completion**

The system shall allow only the Field Commander assigned to an Active task to report its completion.

**FR-08 – Task Completion and Resource Release**

Upon an authorized task completion report, the system shall change the task state to Completed and immediately release all resources reserved for that task.

**FR-09 – Dependency Update**

The system shall automatically change a dependent task from Blocked to Ready when all its predecessor tasks have been completed.

**FR-10 – Reservation Failure Notification**

If a resource reservation fails, the system shall notify the Dispatcher and refresh the displayed task and resource states according to the current database state.

## 1.2 SLA Report Generation

**FR-11 – Monthly SLA Report Generation**

The system shall automatically generate an SLA report at the end of each calendar month.

**FR-12 – SLA Calculation**

The system shall calculate the average elapsed time from incident opening to the completion of its last task, grouped by incident type.

**FR-13 – On-Demand SLA Report**

The system shall allow the System Administrator to generate an SLA report for a selected previous calendar month.

**FR-14 – Report Access Control**

The system shall allow the System Administrator to view generated SLA reports and shall deny report access to unauthorized users.

---

# 2. Non-Functional Requirements (NFR)

**NFR-01 – Reservation Performance**

The system shall process at least 95% of manual resource bundle reservation requests within 3 seconds under a workload of 50 concurrent authenticated users.

**NFR-02 – Authorization Security**

The system shall reject 100% of unauthorized task completion and SLA report access requests in a test set of at least 100 requests, without modifying protected data or disclosing report information.

**NFR-03 – Reservation Reliability**

The system shall ensure zero double-bookings and zero partially committed resource bundles across at least 100 concurrent reservation conflict tests.

**NFR-04 – Dispatcher Usability**

At least 90% of 10 trained Dispatchers shall complete a standard manual resource bundle reservation in no more than five user interactions, excluding login.

**NFR-05 – SLA Report Performance**

The system shall generate an SLA report within 5 seconds in at least 95% of 20 measured executions, using a dataset containing up to 10,000 eligible incidents.

**NFR-06 – Scheduled Report Reliability**

The system shall store exactly one completed SLA report per reporting month across 12 simulated monthly reporting cycles, including repeated scheduler triggers.

*Note: The numerical thresholds defined above are proposed measurable acceptance criteria for the CrisisSync system.*

---

# 3. Requirements Traceability Matrix (RTM)

The following matrix maps each functional and non-functional requirement to its related Use Case and acceptance test.

| Requirement ID | Requirement Description | Type | Related Use Case | Acceptance Test ID |
|---|---|---|---|---|
| FR-01 | Task Eligibility | FR | Allocate Resources for Task | BDD-01 |
| FR-02 | Resource Bundle Validation | FR | Check Resource Availability & Concurrency Control | BDD-02 |
| FR-03 | Atomic Resource Reservation | FR | Check Resource Availability & Concurrency Control | BDD-03 |
| FR-04 | Automatic Resource Allocation | FR | Execute Automated Resource Allocation | BDD-04 |
| FR-05 | Allocation Conflict Recovery | FR | Handle Resource Allocation Conflict | BDD-04 |
| FR-06 | Task Activation | FR | Allocate Resources for Task | BDD-02 |
| FR-07 | Authorized Task Completion | FR | Report Task Completion | BDD-05 |
| FR-08 | Task Completion and Resource Release | FR | Report Task Completion | BDD-05 |
| FR-09 | Dependency Update | FR | Report Task Completion | BDD-06 |
| FR-10 | Reservation Failure Notification | FR | Allocate Resources for Task | BDD-03 |
| FR-11 | Monthly SLA Report Generation | FR | Generate System Reports | BDD-07 |
| FR-12 | SLA Calculation | FR | Generate System Reports | BDD-08 |
| FR-13 | On-Demand SLA Report | FR | Generate System Reports | BDD-09 |
| FR-14 | Report Access Control | FR | Generate System Reports | BDD-09, BDD-12 |
| NFR-01 | Reservation Performance | NFR | Allocate Resources for Task | BDD-10 |
| NFR-02 | Authorization Security | NFR | Report Task Completion; Generate System Reports | BDD-12 |
| NFR-03 | Reservation Reliability | NFR | Check Resource Availability & Concurrency Control | BDD-11 |
| NFR-04 | Dispatcher Usability | NFR | Allocate Resources for Task | BDD-13 |
| NFR-05 | SLA Report Performance | NFR | Generate System Reports | BDD-14 |
| NFR-06 | Scheduled Report Reliability | NFR | Generate System Reports | BDD-07 |

---

# 4. Acceptance Tests (BDD)

## 4.1 Resource Bundle Reservation and Task Completion

### BDD-01 – Task Eligibility

**Scenario: Successful reservation of a Ready task**

Given a Dispatcher is authenticated

And a task is in the Ready state

And all required resources are available

When the Dispatcher requests a valid resource bundle reservation

Then the system shall allow the reservation

And the task shall change to Active.

**Scenario: Reservation of a Blocked task**

Given a task is in the Blocked state

When the Dispatcher attempts to reserve resources

Then the system shall reject the reservation

And the task shall remain Blocked

And no resources shall be reserved for that task.

### BDD-02 – Resource Bundle Validation and Task Activation

**Scenario: Successful resource bundle reservation**

Given a task is in the Ready state

And all required resources are available

And the resource bundle includes exactly one Field Commander

And the bundle satisfies all required personnel roles and equipment types

When the Dispatcher submits the resource bundle

Then the system shall reserve all selected resources

And the task state shall change to Active.

**Scenario: Invalid resource bundle**

Given a task is in the Ready state

And the selected resource bundle does not include a required medic

When the Dispatcher submits the bundle

Then the system shall reject the reservation

And the task shall remain Ready

And no resources shall be reserved for the task.

**Scenario: Resource bundle contains two Field Commanders**

Given a task is in the Ready state

And the selected resource bundle includes two Field Commanders

When the Dispatcher submits the bundle

Then the system shall reject the reservation

And the task shall remain Ready.

### BDD-03 – Atomic Reservation and Failure Notification

**Scenario: Reservation failure due to an unavailable resource**

Given a task is in the Ready state

And the requested bundle contains an unavailable resource

When the Dispatcher attempts to reserve the bundle

Then the system shall roll back the entire reservation transaction

And no resources from the requested bundle shall be reserved for that task

And the task shall remain Ready

And the Dispatcher shall receive a failure notification

And the displayed task and resource states shall be refreshed according to the database.

### BDD-04 – Automatic Allocation and Conflict Recovery

**Scenario: Successful automatic resource allocation**

Given a task is in the Ready state

And multiple valid resource bundles are available

And geographic proximity is the selected allocation criterion

When the Dispatcher requests automatic allocation

Then the system shall select the highest-ranked available resource bundle

And reserve the complete bundle

And change the task state to Active.

**Scenario: Concurrent allocation conflict**

Given two Dispatchers request automatic allocation involving the same resource

And the first Dispatcher successfully reserves the resource

And a suitable alternative resource bundle is available

When the second allocation encounters the conflict

Then the system shall attempt the next available alternative without a new request

And complete the reservation if the alternative bundle remains available.

**Scenario: All allocation alternatives fail**

Given the initial automatic allocation candidate is unavailable

And both alternative allocation attempts fail

When the system processes the automatic allocation request

Then the system shall report the allocation failure

And the task shall remain Ready

And no partial resource bundle shall remain reserved.

### BDD-05 – Authorized Task Completion and Resource Release

**Scenario: Successful task completion**

Given a task is in the Active state

And the assigned Field Commander is authenticated

And the task has reserved resources

When the Field Commander reports task completion

Then the system shall change the task state to Completed

And immediately release all resources reserved for the task

And the released resources shall become Available.

**Scenario: Unauthorized task completion**

Given a task is in the Active state

And Field Commander A is assigned to the task

And Field Commander B is authenticated

When Field Commander B attempts to complete the task

Then the system shall reject the completion request

And the task shall remain Active

And its resources shall remain reserved.

### BDD-06 – Dependency Update

**Scenario: All predecessor tasks are completed**

Given task C is Blocked and depends on tasks A and B

And task A is Completed

And task B is Active

When the assigned Field Commander completes task B

Then the system shall change task B to Completed

And automatically change task C from Blocked to Ready.

**Scenario: A predecessor task remains incomplete**

Given task C is Blocked and depends on tasks A and B

And tasks A and B are Active

When the assigned Field Commander completes task A

Then task A shall become Completed

And task C shall remain Blocked

And task B shall remain Active.

---

## 4.2 SLA Report Generation

### BDD-07 – Monthly SLA Report Generation and Reliability

**Scenario: Automatic monthly report generation**

Given a calendar month has ended

And the system reaches the scheduled month-end reporting trigger

When the scheduler initiates SLA report generation

Then the system shall generate an SLA report for the completed month

And store the report for the System Administrator.

**Scenario: Duplicate scheduler trigger**

Given an SLA report has already been stored for a reporting month

When the scheduler triggers report generation again for the same month

Then the system shall not create a duplicate completed report

And exactly one completed report shall remain stored for that month.

**Scenario: Twelve-month reporting reliability**

Given 12 completed reporting months are simulated

And one of the monthly scheduler triggers is delivered twice

When the scheduler processes all reporting triggers

Then the system shall store exactly 12 completed monthly SLA reports

And no duplicate reports shall exist.

### BDD-08 – SLA Calculation

**Scenario: Calculate average completion time by incident type**

Given two eligible Fire incidents have elapsed times of 60 and 120 minutes from incident opening to their last task completion

And one eligible Road Accident incident has an elapsed time of 30 minutes

When the system generates the SLA report

Then the average duration for Fire incidents shall be 90 minutes

And the average duration for Road Accident incidents shall be 30 minutes

And the report shall display the results grouped by incident type.

### BDD-09 – On-Demand SLA Report and Access Control

**Scenario: Authorized historical SLA report generation**

Given the System Administrator is authenticated

And a previous calendar month is selected

When the System Administrator requests an SLA report

Then the system shall generate the report for the selected month

And display the results to the System Administrator.

**Scenario: Unauthorized report access**

Given a Field Crew Member is authenticated without report-view permission

When the user attempts to access an SLA report

Then the system shall deny access

And no report data shall be displayed.

---

## 4.3 Non-Functional Acceptance Tests

### BDD-10 – Reservation Performance

**Scenario: Reservation response time under concurrent workload**

Given 50 authenticated users are operating concurrently

And at least 100 manual reservation requests are prepared

When the system processes the requests

Then at least 95% of the requests shall receive a final response within 3 seconds.

### BDD-11 – Concurrent Reservation Reliability

**Scenario: Prevent double-booking under concurrent requests**

Given two Dispatchers attempt to reserve the same available resource concurrently

And the test is repeated at least 100 times with the initial resource state reset before each repetition

When the system processes the reservation requests

Then at most one Dispatcher shall successfully reserve the resource in each repetition

And no resource shall be double-booked

And no partially committed resource bundle shall remain.

### BDD-12 – Authorization Security

**Scenario: Reject unauthorized operations**

Given a test set contains at least 100 unauthorized task-completion and SLA-report-access requests

When the requests are submitted to the server

Then 100% of the unauthorized requests shall be rejected

And no protected task or report data shall be modified

And no unauthorized report data shall be disclosed.

### BDD-13 – Dispatcher Usability

**Scenario: Efficient manual resource reservation**

Given 10 trained Dispatchers are participating in a usability test

And each Dispatcher begins with an eligible task open

When each Dispatcher performs the standard manual resource reservation workflow

Then at least 90% of the Dispatchers shall complete the workflow in no more than five user interactions

And login interactions shall not be included in the measurement.

### BDD-14 – SLA Report Performance

**Scenario: SLA report generation response time**

Given a reporting month contains 10,000 eligible incidents

And 20 report-generation executions are prepared

And no other report-generation requests are running

When the system executes the 20 measured report-generation requests

Then at least 95% of the reports shall be generated within 5 seconds.

---

# 5. Assumptions and Clarifications

The SLA metric is defined as the average elapsed time between incident opening and the completion of its last task, grouped by incident type.

The CrisisSync project description does not explicitly specify how cancelled incidents or incidents without completed tasks should be handled in SLA calculations.

For this specification, SLA calculations include closed, non-cancelled incidents with at least one completed task, assigned to the reporting month according to their incident closure date.

This reporting assumption should be confirmed by the project team before implementation.

The numerical thresholds defined in the non-functional requirements are proposed measurable design targets for this assignment.