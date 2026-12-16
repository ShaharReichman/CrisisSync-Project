# Refactoring Plan - before the Assignment 2 submission (17.12, 08:30)

This plan closes the gaps found in the review of Part A (UML model) and Part B (prototype).
Each team member owns a separate set of files. **Nobody edits a file that belongs to someone else**,
so there are no merge conflicts.

**Constraints**
- The requirements do not change (`docs/REQUIREMENTS.md`, prototype behavior).
- `braude-ocsf-plus/**` (OCSF and OCSF+) is frozen. Nobody edits it.
- P0 = must be done before the submission. P1 = only if there is time.
- Work on your own branch and follow `GIT_WORKFLOW.md`.

---

## 1. Review results

### Part A - UML model
| Item | Status | Gap |
| :--- | :--- | :--- |
| Activity 1 and 2 | Good: swimlanes (actors vs. controllers), fork/join, decisions with guards, merge, final node | None |
| ECB class diagram | Good: stereotypes, `<|--` is the only arrow, OCSF/JavaFX/JDBC shown, pattern notes | `ClientAuthController.login(...)` returns `CompletableFuture<EnhancedClient>` and `ClientResourceController.updateEquipment(...)` returns `CompletableFuture<MessageEnvelope>`, which reflects the ECB violation in the client code. `other files/ECB_Class_Diagram.png` (13.12) is older than the `.puml` (16.12) |
| Sequence 1 | PNG is good: alt A-D, loop, opt, ref, `<<create>>` | `diagrams/sequence1_reservation_import.puml` has no alt/loop/opt frames, so the source in Git does not match the PNG. Seq 1 has no `EnhancedClient` lifeline but Seq 2 does |
| Sequence 2 | Good: every message matches the class diagram | None |
| Package | Layers, no cycles | `client.boundary ..> braude-ocsf-plus` documents the ECB violation. Remove it after the fix |
| VP project file | **Critical** | `G05_Assignment2.vpp` (root) was last changed on 7.12. The newer work is in `other files/ECB_Class_Diagram.vpp` and `other files/Sequence2.vpp`. The submission needs **one** `.vpp` file with all six diagrams. `other files/G05_Assignment2.vpp` is a duplicate |

### Part B - prototype
| Requirement | Status |
| :--- | :--- |
| Two separate JARs (`ServerLauncher` / `ClientLauncher`) | OK, but the server JAR is older than the last server commit and must be rebuilt |
| IP and port entered on the login screen | OK (`LoginView`) |
| DB access only on the server, through DAO | OK (`ResourceDAO`, `DatabaseConfig`) |
| `Equipment` table with `version`, `db/schema.sql` | OK, same as the assignment script |
| Race-condition prevention (option B, pessimistic) | OK (`ResourceController.updateEquipment`: `SELECT ... FOR UPDATE`, Available check, commit/rollback) |
| Live broadcast | Works, but the code calls `getSessionManager().broadcast(...)` while the log line and Seq 1 (message 23) say `sendToAllClients` |
| TableView, status ComboBox (3 values), green success / conflict alert | OK (`LogisticsView`) |
| Server monitor (IP, host, status, winner/blocked log) | OK (`ServerMonitorView`, `CrisisSyncServer`) |
| ECB on the client | **Broken**: `LogisticsView` imports `EnhancedClient` and `MessageEnvelope`; `LoginView` passes `EnhancedClient` on |

---

## 2. File ownership (exclusive)

| Owner | Area | Files only this person edits |
| :--- | :--- | :--- |
| Nicole Kaplinsky | Client UI and client controllers | `crisissync-client/**` |
| Dana Weiss | OCSF communication, broadcast, server monitor, release | `crisissync-server/src/main/java/server/boundary/**`, `server/control/CrisisSyncServer.java`, `server/control/ServerEventListener.java`, `server/control/ConnectionStatus.java`, `crisissync-common/src/main/java/common/protocol/**`, JAR build and submission ZIP |
| Eden Chen Ben Mergi | Server logic, concurrency, database | `server/control/ResourceController.java`, `server/dao/**`, `db/**`, `crisissync-common/src/main/java/common/entity/**` |
| Shahar Reichman | Architecture, UML, testing | `diagrams/**`, `other files/*.png`, `other files/*.vpp`, `G05_Assignment2.vpp`, `ARCHITECTURE.md`, `docs/**` |
| Nobody | Frozen | `braude-ocsf-plus/**`, `docs/REQUIREMENTS.md` |

---

## 3. Tasks

### Nicole - branch `feature/nicole-ecb-client` (P0, about 1 hour)
- [ ] `ClientAuthController.login(ip, port)` returns `CompletableFuture<Void>` and keeps the `EnhancedClient` in its field.
- [ ] New method `ClientAuthController.createResourceController(TaskListener listener) : ClientResourceController`
      (throws `IllegalStateException` when not connected). `logout()` does not change.
- [ ] `ClientResourceController.updateEquipment(...)` returns `CompletableFuture<ReservationResult>`
      (existing entity `common.entity.ReservationResult`):
      `response.isOk()` -> `new ReservationResult(true, List.of(), "Equipment #<id> updated successfully.")`,
      otherwise -> `new ReservationResult(false, List.of(equipmentId), response.getStatus() + ": " + response.getErrorMessage())`.
- [ ] `LogisticsView(ClientAuthController authController, String serverInfo)`;
      `resourceController = authController.createResourceController(this)`;
      `showResult(int equipmentId, ReservationResult result, Throwable error)` uses `isSuccess()` / `getMessage()`;
      remove both `il.ac.braude...` imports.
- [ ] `LoginView.clickLogin`: `whenComplete((ignored, error) -> ...)` and `new LogisticsView(authController, ip + ":" + port).show(stage)`.
- [ ] Check: `grep -r "il.ac.braude" crisissync-client/src/main/java/client/boundary` prints nothing.
- [ ] Run server + 2 clients: load, update, conflict, live refresh.
- [ ] After the merge, send Shahar the new method signatures.

### Dana - branch `feature/dana-broadcast` (P0, about 20 minutes) + release
- [ ] `CrisisSyncServer.handleUpdateEquipment`: replace `getSessionManager().broadcast(...)` with
      `sendToAllClients(MessageEnvelope.push(PushType.RESOURCES_UPDATED, update))` (inherited from `AbstractServer`,
      OCSF itself is not changed). Take the client count for the log from `getSessionManager().getConnectedCount()`.
- [ ] Run server + 2 clients: an update on one client refreshes the other automatically.
- [ ] **Release (last, after every merge):** `git pull origin main` -> IntelliJ Maven `package` -> check that both JARs
      are newer than the last commit -> run the 4-station checklist (section 5) -> build `G05_Assignment2.zip` with exactly
      5 files in its root: `G05_Assignment2.vpp`, `SPRINT_BACKLOG.md`, `ARCHITECTURE.md`,
      `G05_Prototype_Server.jar`, `G05_Prototype_Client.jar` -> submit on Moodle with the GitHub link.

### Eden - branch `feature/eden-db-reset` (P0 verification, P1 script)
- [ ] No code change is required. Do **not** move `java.sql` out of `ResourceController` before the submission
      (it would require diagram changes tonight).
- [ ] P1: `db/reset_demo.sql` - puts the 5 rows back to their initial values (status, station, `version = 1`)
      so the defense starts from a clean state. Uses the existing table only, no schema change.
- [ ] In MySQL Workbench: the schema matches `db/schema.sql`. Race test on item 101 from three clients:
      one winner, `version` and `last_status_update` change exactly once.
- [ ] Be ready to explain `FOR UPDATE` -> Available check -> commit / rollback.

### Shahar - branch `feature/shahar-uml-sync` (P0)
- [ ] **One VP file:** put all six diagrams (2 Activity, Class, 2 Sequence, Package) into the root
      `G05_Assignment2.vpp` (Visual Paradigm 18.1), taken from the up-to-date `ECB_Class_Diagram.vpp` and `Sequence2.vpp`.
      Then delete the duplicate `other files/G05_Assignment2.vpp` and decide about `systemModel.vpp`.
- [ ] Seq 1 `.puml`: add the alt A-D, loop, opt and ref frames as in the PNG; add a note that the client controller sends
      through `EnhancedClient.sendRequest` (consistent with Seq 2).
- [ ] After Nicole's merge - class diagram (`.puml` and VP):
      `ClientAuthController.login(ip : String, port : int) : CompletableFuture<Void>`,
      `+createResourceController(listener : TaskListener) : ClientResourceController`,
      `ClientAuthController "1" -- "1" ClientResourceController : creates`,
      `ClientResourceController.updateEquipment(...) : CompletableFuture<ReservationResult>`.
- [ ] After Nicole's merge - package diagram: remove `client.boundary ..> "braude-ocsf-plus"`.
- [ ] Export the PNGs again (Class, Package, Seq 1 if changed) and update "ECB layering in the prototype" in `ARCHITECTURE.md`.
- [ ] Run the 4-station checklist (section 5) on Dana's JARs and report the result.

---

## 4. Order
1. Now, in parallel: Nicole (client fix), Dana (broadcast), Eden (verification), Shahar (one VP file, Seq 1 `.puml`).
2. Nicole merges -> Shahar updates the class and package diagrams and exports the PNGs -> merges.
3. Dana does the release no later than 07:30.
4. **Fallback:** if Nicole's fix is not merged and tested by 23:00, do not merge it. Submit the current code, and Shahar
   does not change the class and package diagrams (the model stays consistent with the code).

## 5. 4-station checklist (defense scenario)
- [ ] Server shows 3 clients as CONNECTED; one client disconnects -> DISCONNECTED; it reconnects.
- [ ] READ: a client loads the table; the server log shows the SELECT.
- [ ] WRITE: one client updates an item; the server log shows the UPDATE; the other two clients refresh automatically;
      the change is visible in MySQL Workbench.
- [ ] Race: all three clients set item 101 to Reserved (different stations) at the same time -> one success, two conflict
      alerts, all three screens show the same state as MySQL, the server log shows the winner and the blocked clients.
- [ ] Every team member can explain their own files and make a live change in them.
