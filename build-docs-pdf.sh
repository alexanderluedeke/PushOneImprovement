#!/usr/bin/env bash

# Creates PDFs from the Markdown documentation of a tag, branch or commit:
#   docs/FEATURES.md               -> PushOneImprovement-Features.pdf
#   docs/Ableton-Push-Controls.md  -> Ableton-Push-1-Controls.pdf
#
# Usage: ../PushOneImprovement-build/build-docs-pdf.sh [<ref>] [<output folder>]
#   <ref>            default: HEAD. Its name is printed in the footer.
#   <output folder>  default: target/docs
#
# Run it from the main folder, not from the build worktree.
# The files are read from <ref>, so uncommitted changes are not included.
# A document which doesn't exist in <ref> is skipped with a warning.
#
# Needs Pandoc and Typst: brew install pandoc typst

set -euo pipefail

cd "$(git rev-parse --show-toplevel)"

REF="${1:-HEAD}"
OUTPUT_DIR="${2:-target/docs}"

for tool in pandoc typst; do
    if ! command -v "$tool" > /dev/null; then
        echo "ERROR: $tool not found. Install it with: brew install pandoc typst" >&2
        exit 1
    fi
done

if ! COMMIT=$(git rev-parse --verify --quiet "$REF^{commit}"); then
    echo "ERROR: '$REF' is not a tag, branch or commit." >&2
    exit 1
fi

# HEAD says nothing to a reader of the PDF
VERSION="$REF"
if [[ "$REF" == "HEAD" ]]; then
    VERSION=$(git rev-parse --short "$COMMIT")
fi

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
mkdir -p "$OUTPUT_DIR"

# --------------------------------------------------
# Page layout
# --------------------------------------------------
cat > "$TMP/layout.typ" <<'TYPST'
#let layout(title: "", version: "", contents: false, body) = {
  set document(title: title)
  set page(
    paper: "a4",
    margin: (x: 2cm, top: 2cm, bottom: 2.2cm),
    footer: context {
      set text(size: 8pt, fill: luma(100))
      [#title · #version #h(1fr) #counter(page).display("1 / 1", both: true)]
    },
  )
  // Both fonts are built into Typst, so the PDF looks the same on every system
  set text(font: "Libertinus Serif", size: 10.5pt, lang: "en")
  show raw: set text(font: "DejaVu Sans Mono", size: 8.5pt)
  set par(leading: 0.6em)
  show link: set text(fill: rgb("#0b57a4"))

  show heading: set block(above: 1.5em, below: 0.8em)
  show heading.where(level: 2): set text(size: 15pt)
  show heading.where(level: 3): set text(size: 12pt)

  show quote.where(block: true): it => block(
    width: 100%, inset: 10pt, fill: luma(245), stroke: (left: 2pt + luma(170)), it.body,
  )

  // Long tables continue on the next page and repeat their header there
  show figure.where(kind: table): set block(breakable: true)
  show table: set par(justify: false)
  show table.cell.where(y: 0): strong
  set table(
    stroke: 0.5pt + luma(200),
    inset: 6pt,
    fill: (_, y) => if y == 0 { luma(235) },
  )
  show table: it => block(width: 100%, align(left, it))

  block(below: 1.5em, text(size: 21pt, weight: "bold", title))
  if contents { outline(title: [Contents], indent: 0pt) }
  body
}
TYPST

# --------------------------------------------------
# Convert one document
# --------------------------------------------------
create_pdf() {

    local source="$1"
    local pdf="$OUTPUT_DIR/$2"
    local name title contents

    if ! git cat-file -e "$COMMIT:$source" 2>/dev/null; then
        echo "WARNING: $source not found in $REF. Skipping." >&2
        return 0
    fi

    name=$(basename "$source" .md)
    git show "$COMMIT:$source" | tr -d '\r' > "$TMP/$name.md"

    # The first heading becomes the title of the PDF, unless another one is given
    title="${3:-$(sed -n 's/^# //p' "$TMP/$name.md" | head -n 1)}"
    awk '!done && /^# / { done = 1; next } { print }' "$TMP/$name.md" > "$TMP/$name-body.md"

    contents=true
    if grep -q '^## Table of contents' "$TMP/$name.md"; then
        contents=false
    fi

    {
        echo '#import "layout.typ": layout'
        echo '#show: layout.with(title: sys.inputs.title, version: sys.inputs.version, contents: sys.inputs.contents == "true")'
        pandoc --from gfm --to typst "$TMP/$name-body.md"
    } > "$TMP/$name.typ"

    typst compile --ignore-system-fonts \
        --input "title=$title" --input "version=$VERSION" --input "contents=$contents" \
        "$TMP/$name.typ" "$pdf"

    echo "Created $pdf"
}

create_pdf docs/FEATURES.md PushOneImprovement-Features.pdf "PushOneImprovement — Feature Documentation"
create_pdf docs/Ableton-Push-Controls.md Ableton-Push-1-Controls.pdf
