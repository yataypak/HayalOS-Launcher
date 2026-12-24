#!/usr/bin/env bash
set -euo pipefail
script="$(cd "$(dirname "$0")" && pwd)/generate-release-notes.sh"
export RUNNER_TEMP
RUNNER_TEMP=$(mktemp -d)
trap 'rm -rf "$RUNNER_TEMP"' EXIT
cd "$RUNNER_TEMP"
git init -q
git config user.name Test
git config user.email test@example.invalid
git commit --allow-empty -qm "fix: first"
git tag previous
notes="$RUNNER_TEMP/notes.md"
bash "$script" v1 HEAD "$notes"
grep -q '^### Hata düzeltmeleri' "$notes"
for i in {2..20}; do git commit --allow-empty -qm "docs $i"; done
bash "$script" v2 HEAD "$notes" missing
grep -q '^### Hata düzeltmeleri' "$notes"
git commit --allow-empty -qm 'rebuild update center'
bash "$script" v3 HEAD "$notes"
grep -q '^### Yenilikler' "$notes"
if grep -q '^### Hata düzeltmeleri' "$notes"; then exit 1; fi
git commit --allow-empty -qm 'fix: last'
bash "$script" v4 HEAD "$notes" previous
grep -q '^### Yenilikler' "$notes"
grep -q '^### Hata düzeltmeleri' "$notes"
bash "$script" v5 previous "$notes" previous
grep -q '^Sürüm: v5' "$notes"
if bash "$script" v6 missing-target "$notes" 2>/dev/null; then exit 1; fi
grep -Fq 'https://hayalos.tech' "$notes"
grep -Fq 'info@hayalos.tech' "$notes"
mkdir -p app/src/main/java/com/hayalos/launcher
: > app/src/main/java/com/hayalos/launcher/HayBookPage.kt
git add app/src/main/java/com/hayalos/launcher/HayBookPage.kt
git commit -qm 'chore: refresh library reader'
bash "$script" v7 HEAD "$notes" HEAD~1
grep -Fq 'HayBook:' "$notes"

