#!/usr/bin/env bash

# Builds the Bitwig extension with release-macos.sh and records what it was built
# from in target/build-info.txt:
#   commit=<full hash of HEAD>
#   branch=<current branch, or HEAD when detached>
#   clean=<yes|no>   whether tracked files had uncommitted changes
#   sha256=<checksum of target/PushOneImprovement.bwextension>
#   built=<ISO 8601 time>
#
# Run it from the main folder, not from the build worktree.
# A later build with release-macos.sh alone changes the extension but not this
# file, so the checksum no longer matches and the build info is known to be stale.

set -e

EXTENSION="target/PushOneImprovement.bwextension"
INFO="target/build-info.txt"

cd "$(git rev-parse --show-toplevel)"

COMMIT=$(git rev-parse HEAD)
BRANCH=$(git rev-parse --abbrev-ref HEAD)
if [ -z "$(git status --porcelain --untracked-files=no)" ]; then
    CLEAN=yes
else
    CLEAN=no
fi

./release-macos.sh

if [ ! -f "$EXTENSION" ]; then
    echo "Build finished, but $EXTENSION is missing." >&2
    exit 1
fi

{
    echo "commit=$COMMIT"
    echo "branch=$BRANCH"
    echo "clean=$CLEAN"
    echo "sha256=$(shasum -a 256 "$EXTENSION" | cut -d' ' -f1)"
    echo "built=$(date +%Y-%m-%dT%H:%M:%S%z)"
} > "$INFO"

echo
echo "Wrote $INFO:"
cat "$INFO"
