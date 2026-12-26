---
name: proj3ct-merge-integration
description: Push the tested integration-preview branch and make integration identical to it with a force-push, then tag the state with a dated tag. Only the user starts it.
disable-model-invocation: true
allowed-tools: Bash(git status:*), Bash(git fetch:*), Bash(git branch --show-current:*), Bash(git log:*), Bash(git rev-parse:*), Bash(git rev-list:*), Bash(git tag --list:*), Bash(git ls-remote:*), Bash(shasum:*), Bash(cat:*), Bash(ls:*)
---

# Promote integration-preview to integration

Typing this command is the user's request to push `integration-preview`, to
overwrite `integration` with it and to push a dated tag. It is not a request to
run the merge script or to build: if the preview is missing or outdated, stop and
point to `/proj3ct-merge-preview`.

`integration-preview` is rebuilt from scratch on every merge run, so its history
doesn't continue from `integration`. That's why `integration` is force-pushed:
afterwards both branches point at the same commit. The dated tags keep the
earlier states reachable.

All commands run in the main folder, `~/Documents/Development/PushOneImprovement`.
Never run them in the `../PushOneImprovement-build` worktree. Never commit
anything on `integration-preview` or `integration`.

## 1. Checks

1. Note the current branch, to return to it at the end.
2. Stop if the working tree has uncommitted changes to tracked files
   (`git status --porcelain --untracked-files=no`). Say which files.
3. Run `git fetch --prune origin`.
4. Stop if there is no local `integration-preview` branch.
5. Note the commits of `origin/integration`, `origin/integration-preview` (if it
   exists) and local `integration-preview`, with short hash and subject.
6. **Build check:** compare `target/build-info.txt` with the extension. It
   counts as built from `integration-preview` only if all of these hold:
   - the file exists and its `commit` equals `git rev-parse integration-preview`,
   - `clean=yes`,
   - its `sha256` equals `shasum -a 256 target/PushOneImprovement.bwextension`.
   If one fails, say which one, warn that this exact state was probably not
   built and tested, and ask whether to go on anyway.
7. If local `integration-preview` and `origin/integration` are already the same
   commit, say so and stop: there is nothing to promote.

## 2. Push

Run these in order, and stop at the first failure without retrying with
`--force`:

```sh
git push --force-with-lease -u origin integration-preview
git push --force-with-lease=integration:<origin/integration commit from step 1.5> origin integration-preview:integration
```

The explicit lease value makes the push fail if someone else changed
`integration` on `origin` since the fetch. If it fails, show the error and the
current `origin/integration` commit.

Then move the local `integration` branch to the same commit, so it doesn't stay
behind: `git branch -f integration integration-preview`. If `integration` is
checked out somewhere (`git worktree list`), skip this and say so.

## 3. Dated tag

Tag the promoted commit with an annotated tag named `integration-YYYY-MM-DD`
(today's date). If that tag already exists locally or on `origin`
(`git ls-remote --tags origin`), append `-2`, `-3`, … Never move or delete an
existing tag.

```sh
git tag -a integration-YYYY-MM-DD integration-preview -m "Promoted integration-preview to integration"
git push origin refs/tags/integration-YYYY-MM-DD
```

## 4. Report

- Old → new commit of `integration`, and confirm that `origin/integration`,
  `origin/integration-preview` and the local branches now point at the same
  commit (`git rev-parse`).
- The tag name, and the command to return to it:
  `git checkout integration-YYYY-MM-DD`.
- The features now in `integration`: the list between the `FEATURES:START` and
  `FEATURES:END` markers in `README.md` on `integration`.

Finally, switch back to the branch noted in step 1, if you left it, and say so.
