---
name: proj3ct-merge-preview
description: Rebuild the integration-preview branch with the merge script, build the Bitwig extension with Maven, and list the manual Push 1 test steps. Only the user starts it.
disable-model-invocation: true
allowed-tools: Bash(git status:*), Bash(git fetch:*), Bash(git branch:*), Bash(git log:*), Bash(git rev-list:*), Bash(git for-each-ref:*), Bash(git diff:*), Bash(ls:*), Bash(cat:*)
---

# Merge all features into integration-preview and build

Typing this command is the user's request to run the merge script. It is not a
request to push: never push, and never touch `integration`.

All commands run in the main folder, `~/Documents/Development/PushOneImprovement`.
Never run them in the `../PushOneImprovement-build` worktree.

## 1. Checks before merging

1. Note the current branch, to return to it at the end.
2. Stop if the working tree has uncommitted changes to tracked files
   (`git status --porcelain --untracked-files=no`). Say which files, and don't
   stash or commit them yourself.
3. Run `git fetch --prune origin`.
4. The script merges `origin/features/*` on top of `origin/refactorings`, so local
   work that isn't pushed is left out without a warning. Check:
   - every local `features/*` branch and `refactorings`: commits ahead of `origin`
     (`git rev-list --count origin/<branch>..<branch>`), with their subjects;
   - local `features/*` branches with no `origin` counterpart.
5. Show the user the list of branches that will be merged, in order. If step 4
   found unpushed commits or local-only branches, list them and ask whether to go
   on anyway. Don't push them yourself. Otherwise continue without asking.

## 2. Run the merge script

Run `../PushOneImprovement-build/merge-all-features-to-preview.sh` (it can take a
minute). It resets `integration-preview` to `origin/refactorings`, merges the
feature branches in order, and regenerates `docs/FEATURES.md` and the feature list
in `README.md`.

If a merge fails:

- Name the branch that failed and the conflicting files
  (`git diff --name-only --diff-filter=U`), with a short note on what collides.
- Don't resolve the conflict, and don't build. The fix belongs in the feature
  branch, not in `integration-preview`.
- Ask the user before cleaning up with `git merge --abort` and
  `git reset --hard origin/refactorings` on `integration-preview`.

## 3. Build

Only after a successful merge, and only on `integration-preview`:

```sh
../PushOneImprovement-build/build-extension.sh
```

It runs `./release-macos.sh` and then writes `target/build-info.txt` with the
commit, a clean-tree flag and the extension's checksum, which
`/proj3ct-merge-integration` and `/proj3ct-release` check. Never run
`./release-macos.sh` directly here.

The build runs `mvn clean install package` with Java 21 and can take several
minutes. It also runs the automated tests in `src/test`; a failing test stops the
build.

- If it fails to compile, show the first compiler or Maven error with file and
  line, and which feature branch changed that file.
- If tests fail, list them by their display name with the expected and the actual
  value, and the feature branch each test file comes from. A test that passes on
  its own branch but fails here means that two features don't work together: say
  which ones, if that is easy to tell. Don't fix or disable the test here.

On success, give the full path of the newest `target/*.bwextension`. To install
it, the user copies it to `~/Documents/Bitwig Studio/Extensions/`, removes a
`DrivenByMoss.bwextension` from there (same controllers, keep only one of them), and
restarts the controller in Bitwig, or Bitwig itself.

## 4. Report

- The merged branches, and the commits each one brought in since the last run if
  that is easy to tell.
- Whether `docs/FEATURES.md` and the README feature list were regenerated.
- Build result and the extension's path.
- **Automated tests:** how many passed, failed and were skipped, and why the
  skipped ones were skipped.
- **Manual test steps:** a successful build doesn't mean the features work, and
  the automated tests cover only some of them, with a mock of Bitwig. For each file in `docs/features/`, in order, write
  2–4 short steps to check that feature on the Push 1, based on its description.
Finally, switch back to the branch noted in step 1 and say so. The built
extension in `target/` is ignored by Git and stays in place.

End the report with the push command, for the user to run after testing, as the
very last thing, exactly in this form. Don't run it.

> **⚠️ Push after testing:**
> ```sh
> git push --force-with-lease -u origin integration-preview
> ```
