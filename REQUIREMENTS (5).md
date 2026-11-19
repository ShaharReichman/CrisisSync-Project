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

The system shall accept a resource bundle only if it satisfies all required personnel roles and equipment types, includes exactly one Field Commander, and contains only resources in the Available state.

**FR-03 – Atomic Resource Reservation**

The system shall reserve the complete resource bundle in a single SQL transaction that locks all requested resource records. If any requested resource is not Available, the system shall roll back the entire transaction so that no resource is reserved and the task remains Ready.

**FR-04 – Task Activation**

The system shall change a task's state from Ready to Active only after its entire required resource bundle has been successfully reserved.

**FR-05 – Reservation Failure Notification**

If a resource reservation fails, the system shall notify the Dispatcher with a message naming the unavailable resource(s) and shall refresh the displayed task and resource states according to the current database state.

**FR-06 – Automatic Resource Allocation**

The system shall allow a Dispatcher to request automatic allocation of a complete resource bundle according to a selected allocation criterion, and shall support at least the criterion "nearest available resource to the incident location".

**FR-07 – Allocation Conflict Recovery**

When an automatic allocation encounters a resource reserved concurrently by another allocation, the system shall automatically try the next-best available resource, up to two alternative attempts, without requiring a new Dispatcher request. If no valid alternative is available, the allocation shall fail and the task shall remain Ready.

**FR-08 – Authorized Task Completion**

The system shall allow only the Field Commander assigned to an Active task to report its completion.

**FR-09 – Task Completion and Resource Release**

Upon an authorized task completion report, the system shall change the task state to Completed and set all resources reserved for that task to Available in the same transaction.

**FR-10 – Dependency Update**

The system shall automatically change a dependent task from Blocked to Ready when all its predecessor tasks have been completed.

## 1.2 SLA Report Generation

**FR-11 – Monthly SLA Report Generation**

The system shall automatically generate the SLA report for the previous calendar month at 00:05 on the first day of each month, according to the server system clock.

**FR-12 – SLA Calculation**

The system shall calculate, for each incident type, the average elapsed time from incident opening to the completion of the incident's last completed task. Only Closed incidents whose closure date falls within the reporting month shall be included; Cancelled incidents and incidents without any Completed task shall be excluded.

**FR-13 – On-Demand SLA Report**

The system shall allow the System Administrator to generate an SLA report for a selected calendar month earlier than the current month, and shall reject the selection of the current month or a future month.

**FR-14 – Report Access Control**

The system shall allow only users with the System Administrator role to generate or view SLA reports, and shall reject such requests from all other roles.

---

# 2. Non-Functional Requirements (NFR)

**NFR-01 – Reservation Performance (Performance)**

The system shall complete at least 95% of manual resource bundle reservation requests within 2 seconds, with 50 concurrently connected users.

*Measurement:* A load test with 50 simulated clients submits 100 reservation requests; the time from sending each request to receiving the final response is recorded, and the 95th percentile must be ≤ 2 seconds.

**NFR-02 – SLA Report Performance (Performance)**

The system shall generate the SLA report for a month containing up to 10,000 incidents within 10 seconds.

*Measurement:* The database is loaded with 10,000 incidents in one month; the report is generated 20 times and the time of each execution is recorded. All 20 executions must be ≤ 10 seconds.

**NFR-03 – Credential and Communication Security (Security)**

The system shall store user passwords only as bcrypt hashes with a cost factor of at least 12, and shall encrypt all client-server communication using TLS 1.2 or higher.

*Measurement:* The users table is inspected to verify that every password value is a bcrypt hash with cost ≥ 12; a client connection without TLS is attempted and must be refused.

**NFR-04 – Server-Side Authorization (Security)**

The system shall enforce role authorization on the server and shall reject 100% of unauthorized task-completion and SLA-report requests, without modifying any data or returning any report data.

*Measurement:* 100 unauthorized requests (task completion by a non-assigned Field Commander and SLA report requests by non-administrator users) are sent directly to the server; the number of rejected requests is counted (must be 100) and the database is checked for unchanged task, resource and report data.

**NFR-05 – Reservation Reliability (Reliability)**

The system shall ensure that when two or more Dispatchers reserve the same resource simultaneously, exactly one reservation succeeds, with zero double bookings and zero partially reserved bundles.

*Measurement:* A concurrent reservation test on the same resource is repeated 100 times, resetting the resource state before each repetition; in every repetition exactly one reservation must succeed and the database must contain no double booking or partial bundle.

**NFR-06 – Scheduled Report Reliability (Reliability)**

If the server is down at the scheduled report time, the system shall generate the missed SLA report within 5 minutes after restart, and shall store exactly one completed SLA report per reporting month.

*Measurement:* The server is stopped before the scheduled time and restarted afterwards; the time until the report is stored is measured (must be ≤ 5 minutes). Over 12 simulated months, including one duplicated scheduler trigger, the number of stored reports must be exactly 12.

**NFR-07 – Dispatcher Usability (Usability)**

At least 90% of trained Dispatchers shall complete a manual resource bundle reservation from the incident status screen in no more than 3 user actions, and every error message shall be displayed within 1 second.

*Measurement:* 10 trained Dispatchers perform the reservation workflow; the number of user actions (clicks/selections, excluding login) is counted for each, and at least 9 of 10 must use ≤ 3 actions. The time from a failed request to the display of the error message is measured and must be ≤ 1 second.

---

# 3. Requirements Traceability Matrix (RTM)

The following matrix maps each functional and non-functional requirement to its related Use Case and acceptance test.

| Requirement ID | Requirement Description | Type | Related Use Case | Acceptance Test ID |
|---|---|---|---|---|
| FR-01 | Task Eligibility | FR | Allocate Resources for Task | AT-01 |
| FR-02 | Resource Bundle Validation | FR | Check Resource Availability & Concurrency Control | AT-02 |
| FR-03 | Atomic Resource Reservation | FR | Check Resource Availability & Concurrency Control | AT-03 |
| FR-04 | Task Activation | FR | Allocate Resources for Task | AT-01 |
| FR-05 | Reservation Failure Notification | FR | Allocate Resources for Task | AT-03 |
| FR-06 | Automatic Resource Allocation | FR | Execute Automated Resource Allocation | AT-04 |
| FR-07 | Allocation Conflict Recovery | FR | Handle Resource Allocation Conflict | AT-04 |
| FR-08 | Authorized Task Completion | FR | Report Task Completion | AT-05 |
| FR-09 | Task Completion and Resource Release | FR | Report Task Completion | AT-05 |
| FR-10 | Dependency Update | FR | Report Task Completion | AT-06 |
| FR-11 | Monthly SLA Report Generation | FR | Generate System Reports | AT-07 |
| FR-12 | SLA Calculation | FR | Generate System Reports | AT-08 |
| FR-13 | On-Demand SLA Report | FR | Generate System Reports | AT-09 |
| FR-14 | Report Access Control | FR | Generate System Reports | AT-10 |
| NFR-01 | Reservation Performance | NFR | Allocate Resources for Task | AT-11 |
| NFR-02 | SLA Report Performance | NFR | Generate System Reports | AT-12 |
| NFR-03 | Credential and Communication Security | NFR | Manage Users and System Data | AT-13 |
| NFR-04 | Server-Side Authorization | NFR | Report Task Completion; Generate System Reports | AT-10 |
| NFR-05 | Reservation Reliability | NFR | Check Resource Availability & Concurrency Control | AT-14 |
| NFR-06 | Scheduled Report Reliability | NFR | Generate System Reports | AT-07 |
| NFR-07 | Dispatcher Usability | NFR | Allocate Resources for Task | AT-15 |

---

# 4. Acceptance Tests (BDD)

## 4.1 Resource Bundle Reservation and Task Completion

### AT-01 – Task Eligibility and Task Activation

**Scenario: Successful reservation of a Ready task**

Given a Dispatcher is authenticated

And task "T-1" is in the Ready state

And Field Commander "FC-7", Operator "OP-3", Bulldozer "BD-2" and Medic "MD-4" are Available

When the Dispatcher reserves "FC-7", "OP-3", "BD-2" and "MD-4" for task "T-1"

Then all four resources are Reserved for task "T-1"

And task "T-1" changes to the Active state.

**Scenario: Reservation of a Blocked task**

Given task "T-2" is in the Blocked state

When the Dispatcher attempts to reserve resources for task "T-2"

Then the system rejects the reservation with the message "Task is not Ready"

And task "T-2" remains Blocked

And no resources are reserved for task "T-2".

### AT-02 – Resource Bundle Validation

**Scenario: Bundle missing a required role**

Given task "T-1" is in the Ready state and requires a Medic

And the selected resource bundle does not include a Medic

When the Dispatcher submits the bundle

Then the system rejects the reservation with the message "Missing required role: Medic"

And task "T-1" remains Ready

And no resources are reserved.

**Scenario: Bundle contains two Field Commanders**

Given task "T-1" is in the Ready state

And the selected resource bundle includes Field Commanders "FC-7" and "FC-8"

When the Dispatcher submits the bundle

Then the system rejects the reservation with the message "A bundle must contain exactly one Field Commander"

And task "T-1" remains Ready.

**Scenario: Bundle contains faulty equipment**

Given task "T-1" is in the Ready state

And Bulldozer "BD-5" is in the Faulty state

When the Dispatcher submits a bundle that includes "BD-5"

Then the system rejects the reservation with the message "BD-5 is faulty and cannot be reserved"

And task "T-1" remains Ready.

### AT-03 – Atomic Reservation and Failure Notification

**Scenario: One resource becomes unavailable before confirmation**

Given task "T-1" is in the Ready state

And the Dispatcher selected "FC-7", "OP-3", "BD-2" and "MD-4"

And Medic "MD-4" became Unavailable before the Dispatcher confirmed

When the Dispatcher confirms the reservation

Then the system rolls back the entire transaction

And "FC-7", "OP-3" and "BD-2" remain Available

And task "T-1" remains Ready

And the Dispatcher receives the message "Reservation failed: MD-4 is not available"

And the Dispatcher's screen is refreshed according to the database state.

### AT-04 – Automatic Allocation and Conflict Recovery

**Scenario: Successful automatic allocation by nearest resource**

Given task "T-1" is in the Ready state

And Bulldozer "BD-2" is 3 km and Bulldozer "BD-6" is 12 km from the incident, both Available

When the Dispatcher requests automatic allocation with the criterion "nearest available resource"

Then the system reserves "BD-2" and the nearest available resource for every other required slot

And task "T-1" changes to the Active state.

**Scenario: Concurrent allocation conflict**

Given tasks "T-1" and "T-9" are in the Ready state and both require a Bulldozer

And "BD-2" is the nearest Bulldozer to both incidents and "BD-6" is the next nearest

When automatic allocation is requested for both tasks at the same moment

Then one task receives "BD-2"

And the other task automatically receives "BD-6" without a new Dispatcher request

And both tasks change to the Active state.

**Scenario: No alternative available**

Given task "T-9" is in the Ready state and requires a Bulldozer

And all Bulldozers are Reserved or Faulty

When the Dispatcher requests automatic allocation for task "T-9"

Then the system reports "Automatic allocation failed: no available Bulldozer"

And task "T-9" remains Ready

And no partial resource bundle remains reserved.

### AT-05 – Authorized Task Completion and Resource Release

**Scenario: Successful task completion**

Given task "T-1" is in the Active state

And Field Commander "FC-7" is assigned to task "T-1" and is authenticated

And "FC-7", "OP-3", "BD-2" and "MD-4" are Reserved for task "T-1"

When "FC-7" reports completion of task "T-1"

Then task "T-1" changes to the Completed state

And "FC-7", "OP-3", "BD-2" and "MD-4" change to the Available state.

**Scenario: Unauthorized task completion**

Given task "T-1" is in the Active state and its assigned Field Commander is "FC-7"

And Field Commander "FC-8" is authenticated

When "FC-8" attempts to complete task "T-1"

Then the system rejects the request with the message "Only the assigned Field Commander can complete this task"

And task "T-1" remains Active

And its resources remain Reserved.

### AT-06 – Dependency Update

**Scenario: All predecessor tasks are completed**

Given task "C" is Blocked and depends on tasks "A" and "B"

And task "A" is Completed

And task "B" is Active

When the assigned Field Commander completes task "B"

Then task "B" changes to Completed

And task "C" automatically changes from Blocked to Ready.

**Scenario: A predecessor task remains incomplete**

Given task "C" is Blocked and depends on tasks "A" and "B"

And tasks "A" and "B" are Active

When the assigned Field Commander completes task "A"

Then task "A" changes to Completed

And task "C" remains Blocked.

---

## 4.2 SLA Report Generation

### AT-07 – Monthly SLA Report Generation and Reliability

**Scenario: Automatic monthly report generation**

Given the month of March has ended

When the server system clock reaches April 1 at 00:05

Then the system generates the SLA report for March

And stores it for the System Administrator.

**Scenario: Server down at the scheduled time**

Given the server is down from March 31 at 22:00 until April 1 at 07:00

When the server restarts at 07:00

Then the SLA report for March is generated and stored by 07:05.

**Scenario: Duplicate scheduler trigger**

Given an SLA report for March has already been stored

When the scheduler triggers report generation for March again

Then the system does not create a duplicate report

And exactly one report for March remains stored.

### AT-08 – SLA Calculation

**Scenario: Calculate average duration by incident type**

Given in March two Fire incidents were closed with durations of 3 hours and 5 hours from opening to the completion of their last task

And one Road Accident incident was closed with a duration of 2 hours

And one Fire incident was Cancelled

When the system generates the SLA report for March

Then the average duration for Fire incidents is 4 hours, based on 2 incidents

And the average duration for Road Accident incidents is 2 hours, based on 1 incident

And the Cancelled incident is not included

And the results are displayed grouped by incident type.

### AT-09 – On-Demand SLA Report

**Scenario: Report for a previous month**

Given the System Administrator is authenticated

And the current month is May

When the System Administrator requests the SLA report for March

Then the system generates the report for March

And displays it to the System Administrator.

**Scenario: Current or future month selected**

Given the System Administrator is authenticated

And the current month is May

When the System Administrator requests the SLA report for May or for July

Then the system rejects the request with the message "Only previous months can be selected".

### AT-10 – Report Access Control and Server-Side Authorization

**Scenario: Unauthorized report access**

Given a Dispatcher is authenticated

When a request to view or generate an SLA report is sent from the Dispatcher's session to the server

Then the server rejects the request with "Access denied"

And no report data is returned.

**Scenario: Bulk unauthorized requests**

Given a test set of 100 unauthorized requests is prepared, including task-completion requests from non-assigned Field Commanders and SLA report requests from Dispatchers, Field Commanders and Field Crew Members

When all 100 requests are sent directly to the server

Then all 100 requests are rejected

And no task, resource or report data is modified

And no report data is returned.

---

## 4.3 Non-Functional Acceptance Tests

### AT-11 – Reservation Performance

**Scenario: Reservation response time under concurrent workload**

Given 50 users are connected to the server concurrently

And 100 manual reservation requests are prepared

When the requests are submitted and the response time of each is recorded

Then at least 95% of the requests receive a final response within 2 seconds.

### AT-12 – SLA Report Performance

**Scenario: SLA report generation time**

Given the reporting month contains 10,000 incidents

When the SLA report is generated 20 times and each execution time is recorded

Then every execution completes within 10 seconds.

### AT-13 – Credential and Communication Security

**Scenario: Password storage and encrypted communication**

Given user "dana" exists in the system

When the users table is inspected

Then the password of "dana" is stored as a bcrypt hash with a cost factor of at least 12

When a client attempts to connect to the server without TLS

Then the server refuses the connection.

### AT-14 – Concurrent Reservation Reliability

**Scenario: Prevent double booking under concurrent requests**

Given two Dispatchers attempt to reserve the same available Bulldozer "BD-2" concurrently

And the test is repeated 100 times with the resource state reset before each repetition

When the system processes the reservation requests

Then exactly one Dispatcher successfully reserves "BD-2" in each repetition

And no resource is double-booked

And no partially reserved bundle remains in the database.

### AT-15 – Dispatcher Usability

**Scenario: Efficient manual resource reservation**

Given 10 trained Dispatchers participate in a usability test

And each Dispatcher starts from the status screen of an incident with a Ready task

When each Dispatcher performs the manual reservation workflow

Then at least 9 of the 10 Dispatchers complete it in no more than 3 user actions, excluding login

When a reservation fails because a resource is unavailable

Then the error message naming the resource is displayed within 1 second.
