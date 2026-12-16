# CLAUDE.md - Instructions for AI agents in CrisisSync

## Project at a glance
- Course 61756, Assignment 2: CrisisSync. UML model in ECB form plus a distributed prototype (1 server + 3 clients).
- Maven modules: `braude-ocsf-plus` (OCSF + EnhancedClient/EnhancedServer/MessageEnvelope), `crisissync-common`
  (`common.entity`, `common.protocol`), `crisissync-server` (`server.boundary`, `server.control`, `server.dao`),
  `crisissync-client` (`client.boundary`, `client.control`).
- Diagrams: `diagrams/*.puml` (PlantUML sources), PNG and `.vpp` files in `other files/`.
- Requirements: `docs/REQUIREMENTS.md`, the project story PDF and the Assignment 2 PDF.
- All model text, code, SQL and documentation must be in professional English.

## Before answering about missing files, bugs or teammates' work
Always check the real state first. Never answer from memory or from one branch only.

```bash
git fetch --all --prune
git status                              # local uncommitted / untracked changes
git branch -a -vv                       # ahead / behind for every branch
git log --oneline --graph --all -n 15
git diff --stat HEAD origin/main        # what main has that this copy does not
```

- Compare the local copy with `origin/main` and with every other remote branch (for example `origin/nicole`).
- Report uncommitted changes and stashes (`git stash list`).
- If a teammate says a change exists, find the commit or branch that contains it. If it is in no branch,
  say it is probably only on the teammate's computer (not committed or not pushed).

## Warn immediately when
- The local branch is behind `origin/main` (`git status` says "behind"). Suggest `git pull origin main`.
- A JAR is older than the source it is built from. Compare the dates of `crisissync-*/target/G05_Prototype_*.jar`
  with the last commit or edit of `crisissync-*/src`. If needed, check a class inside the JAR with `javap`.
  The JARs are built in IntelliJ: Maven window -> root project -> Lifecycle -> `package`.
  (`mvn` is not on the PATH on this machine.)

## Architecture rules (ECB) - do not break them
- Boundary classes (screens, launchers, external-system adapters) talk ONLY to control classes.
  They never call entity behavior directly, the data layer (`server.dao`, `java.sql`) or the network client.
- Client screens (`client.boundary`) go through `client.control` controllers. They should not create,
  hold or call `EnhancedClient`, and should not depend on `MessageEnvelope`.
- Only the server reaches the database, and only through `server.dao`. Clients use OCSF messages only.
- Dependencies are one-way with no cycles:
  boundary -> control -> dao -> jdbc. The common entities and protocol are used by all layers.
- No class or lifeline named `System` in any diagram.
- In the class diagram the only arrow is generalization (`<|--`). Associations are plain lines with a verb
  and multiplicities.
- Every sequence-diagram lifeline is a class in the class diagram, and every message matches a method name and
  its parameters exactly.

## When changing code
- Keep code and diagrams consistent. If a class or method name changes, list the diagram updates that are needed.
- After a code change, compile it and run the server and at least two clients against MySQL before calling it done.
  Then remind the team to rebuild the JARs.
- Follow `GIT_WORKFLOW.md`. Never commit build output, `.idea/` or IDE files.
