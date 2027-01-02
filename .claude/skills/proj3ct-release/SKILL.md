---
name: proj3ct-release
description: Publish a GitHub release for a dated integration tag, with the built Bitwig extension and the documentation PDFs attached and the feature documentation as release notes. Only the user starts it.
disable-model-invocation: true
allowed-tools: Bash(git status:*), Bash(git fetch:*), Bash(git branch --show-current:*), Bash(git log:*), Bash(git show:*), Bash(git diff:*), Bash(git rev-parse:*), Bash(git tag --list:*), Bash(git ls-remote:*), Bash(gh auth status:*), Bash(gh release list:*), Bash(gh release view:*), Bash(shasum:*), Bash(cat:*), Bash(ls:*)
---

# Publish a release for an integration tag

Typing this command is the user's request to create one GitHub release. It is not
a request to merge, promote or push branches: if `integration` hasn't been
promoted and tagged yet, stop and point to `/proj3ct-merge-preview` and
`/proj3ct-merge-integration`.

The release uploads the extension that was built and tested locally. Never build
on GitHub, and never upload a file that wasn't built from the release's commit.

All commands run in the main folder, `~/Documents/Development/PushOneImprovement`.
Never run them in the `../PushOneImprovement-build` worktree. Never commit
anything, and never move, delete or create tags here.

## 1. Choose the tag

1. Run `git fetch --prune --tags origin`.
2. If the user named a tag as argument, use it. Otherwise use the newest
   `integration-YYYY-MM-DD[-N]` tag that points at `origin/integration`
   (`git tag --list 'integration-*' --points-at origin/integration`). If there is
   none, stop: `integration` hasn't been tagged.
3. Stop if the tag doesn't exist on `origin` (`git ls-remote --tags origin`).
4. Stop if a release for this tag already exists (`gh release view <tag>`). Never
   edit or delete an existing release here.
5. Stop if `gh auth status` fails, and ask the user to run `! gh auth login`.

## 2. Check the build

The file to upload is `target/PushOneImprovement.bwextension`. It must come from the
tag's commit. Check `target/build-info.txt`, written by
`../PushOneImprovement-build/build-extension.sh`:

- The file exists and its `commit` equals `git rev-parse <tag>^{commit}`.
- `clean=yes`: there were no uncommitted changes when it was built.
- Its `sha256` equals `shasum -a 256 target/PushOneImprovement.bwextension`. If not,
  the extension was rebuilt later, for example with `./release-macos.sh` alone.

If one check fails, say which one and stop. Don't build here: the user builds
and tests the right state with `/proj3ct-merge-preview`, or checks out the tag
and runs `../PushOneImprovement-build/build-extension.sh` themselves.

## 3. Write the release notes

Collect:

- **Date** from the tag name, and the **DrivenByMoss version**: the project's own
  `<version>` in `git show <tag>:pom.xml` (not a dependency or plugin version).
- **Previous release:** the newest published, non-draft release in
  `gh release list`. If there is none, this is the first release.
- **Feature documentation:** `git show <tag>:docs/FEATURES.md` without its
  `# Feature Documentation` heading. Keep the `---` separators and the `###`
  feature headings.
- **Controls reference:** whether the tag contains
  `docs/Ableton-Push-Controls.md` (`git ls-tree <tag> docs/`). If it doesn't,
  leave out the *Controls* section below and say so in step 4.
- **Documentation PDFs:** create them from the tag, in the temporary folder:
  `../PushOneImprovement-build/build-docs-pdf.sh <tag> <tmp>`. It writes
  `PushOneImprovement-Features.pdf` and `Ableton-Push-1-Controls.pdf`, and skips
  a document the tag doesn't contain. If Pandoc or Typst is missing, stop and ask
  the user to run `! brew install pandoc typst`.

Write the notes to a temporary file outside the repository (`mktemp`), in this
order:

```markdown
Workflow improvements for the **Ableton Push 1**, based on DrivenByMoss <version>.

## Install

1. Download `PushOneImprovement.bwextension` below.
2. Copy it to your Bitwig extensions folder (`~/Documents/Bitwig Studio/Extensions/`
   on macOS) and remove `DrivenByMoss.bwextension` from there, whether it is the
   original or an earlier release of this project. Keep only one of them.
3. Restart Bitwig, or turn the Push controller off and on in the settings.

<what README.md in the tag says about which features are on by default and where to
change that; don't write it from memory or copy it from the previous release>

## Controls

[Push 1 controls reference](https://github.com/alexanderluedeke/PushOneImprovement/blob/<tag>/docs/Ableton-Push-Controls.md):
what each button and knob does, and where it differs from DrivenByMoss.
Also below as `Ableton-Push-1-Controls.pdf`.

## Changes since <previous tag>

<only if there is a previous release, see below>

## Features

Also below as `PushOneImprovement-Features.pdf`.

<feature documentation>
```

**Changes since the previous release:** the branches are rebuilt on every merge,
so the commit history between two tags isn't meaningful. Compare the two tags'
trees instead:

- `git diff --name-status <prev> <tag> -- docs/features/`: a new file is a new
  feature, a deleted file a removed one, a modified file a changed description.
  Name them by their `###` heading.
- `git diff --stat <prev> <tag> -- src/`: if code changed beyond the features
  above, read the diff and add one line per user-visible change or fix, written
  for Push users, not developers.
- If nothing changed in `src/` or `docs/features/`, write "Documentation updates
  only." Drop the section if there is no previous release.

## 4. Confirm and publish

Show the user, then ask whether to publish:

- tag, commit and title: `PushOneImprovement <date> (based on DrivenByMoss <version>)`
- the files to upload: `target/PushOneImprovement.bwextension` and the documentation
  PDFs from step 3. Give their full paths, so the user can open and check them.
  Don't upload `DrivenByMoss-Manual.pdf`: it describes the original.
- the full release notes

The release is public as soon as it's created. Only after the user agrees:

```sh
gh release create <tag> target/PushOneImprovement.bwextension \
  <tmp>/PushOneImprovement-Features.pdf <tmp>/Ableton-Push-1-Controls.pdf \
  --verify-tag --latest \
  --title "PushOneImprovement <date> (based on DrivenByMoss <version>)" \
  --notes-file <tmp>/notes.md
```

Leave out a PDF that wasn't created because the tag doesn't contain its document.

Keep the file name `PushOneImprovement.bwextension`: a name with a version or date makes
users end up with two extensions in their folder instead of replacing one.

## 5. Report

- The release URL (`gh release view <tag> --json url -q .url`).
- The uploaded assets with their sizes.
- That this release is now marked as Latest, and which release was before.
