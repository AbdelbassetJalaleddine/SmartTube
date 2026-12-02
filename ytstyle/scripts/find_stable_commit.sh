#!/usr/bin/env bash
# Finds the upstream SmartTube commit that matches the current official STABLE release.
#
# How: the official stable update manifest says which version is stable (e.g. 32.80 / code 2470).
# Upstream bumps versionCode in smarttubetv/build.gradle with each build, so the stable release is
# the last commit on upstream master before versionCode went above the stable code.
#
# Usage:  ytstyle/scripts/find_stable_commit.sh [upstream-ref]     (default: upstream/master)
# Prints: <commit-sha> <versionName> <versionCode>
set -euo pipefail

REF="${1:-upstream/master}"
MANIFEST_URL="${STABLE_MANIFEST_URL:-https://github.com/yuliskov/SmartTubeNext/releases/download/latest/smarttube_stable2.json}"
GRADLE="smarttubetv/build.gradle"

json=$(curl -fsSL --retry 3 "$MANIFEST_URL")
stable=$(printf '%s' "$json" | jq -r '
  to_entries
  | map(select((.value | type) == "object" and (.value | has("versionCode"))))
  | max_by(.value.versionCode)
  | "\(.key) \(.value.versionCode)"')
stable_name=${stable% *}
stable_code=${stable#* }

if ! [[ "$stable_code" =~ ^[0-9]+$ ]]; then
  echo "Could not read the stable version from $MANIFEST_URL" >&2
  exit 1
fi

code_at() {
  git show "$1:$GRADLE" 2>/dev/null | grep -m1 -oE 'versionCode +[0-9]+' | grep -oE '[0-9]+' || echo 0
}

oldest_newer=""
for c in $(git rev-list --first-parent "$REF" -- "$GRADLE"); do
  if [ "$(code_at "$c")" -gt "$stable_code" ]; then
    oldest_newer="$c"
  else
    break
  fi
done

if [ -z "$oldest_newer" ]; then
  target=$(git rev-parse "$REF")
else
  target=$(git rev-parse "${oldest_newer}^1")
fi

found_code=$(code_at "$target")
if [ "$found_code" != "$stable_code" ]; then
  echo "Warning: commit $target has versionCode $found_code, stable is $stable_code" >&2
fi

echo "$target $stable_name $stable_code"
