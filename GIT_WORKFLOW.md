# Git Workflow - CrisisSync team

## Iron rule
Code moves between team members **only through Git/GitHub**.
No code is pasted into Google Docs, WhatsApp, email or chat. If it is not pushed, it does not exist for the team.

## Fixed order of work
1. **Get the latest version before you start**
   ```bash
   git switch main
   git pull origin main
   ```
2. **Work on your own branch**, named `feature/<name>-<task>`:
   ```bash
   git switch -c feature/dana-package-diagram
   ```
3. **Check that it builds.** In IntelliJ: Maven -> root project -> Lifecycle -> `package`.
   If you changed client or server code, run the server and at least two clients once.
4. **Commit and push BEFORE you ask a teammate to look at your code**
   ```bash
   git add <the files you changed>
   git commit -m "short description of what and why"
   git push -u origin feature/dana-package-diagram
   ```
5. **Bring it into main.** Open a Pull Request on GitHub (`feature/...` -> `main`) and merge it there.
   Or, on your computer:
   ```bash
   git switch main
   git pull origin main
   git merge feature/dana-package-diagram
   git push origin main
   ```
6. Tell the team in the group chat: "pushed <branch / commit>". Send the name only, never the code.

## Daily sync check (copy-paste)
```bash
git fetch --all --prune
git status
git branch -a -vv
git log --oneline --graph --all -n 15
```
- `behind` = GitHub has commits you do not have -> `git pull origin main`
- `ahead` = you have commits that are not on GitHub -> `git push`
- `Changes not staged` / `Untracked files` = work that is not saved in Git yet

## Before the submission or the defense
```bash
git switch main
git pull origin main
git status            # must say: up to date, nothing to commit
```
Then rebuild both JARs (`G05_Prototype_Server.jar`, `G05_Prototype_Client.jar`) from this exact version.

## Never
- `git push --force` to `main`
- Committing `target/`, `.idea/`, `*.iml`, `*.class`, `*.vpp.bak`, `*.vpp.lck` (already in `.gitignore`)
- Editing on an old branch without pulling `main` first
