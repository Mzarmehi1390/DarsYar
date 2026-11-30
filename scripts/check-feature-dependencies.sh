#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ANDROID_ROOT="$ROOT/android"

# Temporary, explicit debt register. Remove each entry as its feature boundary
# is repaired. Any new feature-to-feature edge fails CI immediately.
declare -A ALLOWED_BASELINE=(
  [":feature:dashboard->:feature:planner"]=1
  [":feature:statistics->:feature:planner"]=1
)

declare -A FOUND=()
while IFS= read -r -d '' file; do
  module="${file#"$ANDROID_ROOT/"}"
  module="${module%%/build.gradle.kts}"
  [[ "$module" == feature/* ]] || continue
  module="${module//\//:}"
  source=":$module"

  while IFS= read -r target; do
    [[ -n "$target" ]] || continue
    edge="$source->$target"
    FOUND["$edge"]=1
    if [[ -z "${ALLOWED_BASELINE[$edge]+x}" ]]; then
      echo "::error file=$file::Forbidden feature-to-feature dependency: $edge"
      exit 1
    fi
  done < <(grep -Eo 'project\(":feature:[^"]+"\)' "$file" | sed -E 's/project\("([^"]+)"\)/\1/' | sort -u || true)
done < <(find "$ANDROID_ROOT/feature" -name build.gradle.kts -print0)

for edge in "${!ALLOWED_BASELINE[@]}"; do
  if [[ -z "${FOUND[$edge]+x}" ]]; then
    echo "::error::Architecture debt entry is stale; remove it from ALLOWED_BASELINE: $edge"
    exit 1
  fi
done

echo "Feature dependency boundary check passed."
echo "Temporary baseline debt: ${#ALLOWED_BASELINE[@]} known edge(s); no new feature coupling."
