#!/usr/bin/env bash
# Upload the built plugin ZIP to the JetBrains Marketplace.
#
# Token resolution order:
#   1. PUBLISH_TOKEN environment variable
#   2. PUBLISH_TOKEN in .env next to the repository root
#
# Usage:
#   scripts/publish-marketplace.sh [--dry-run] [path/to/plugin.zip]
#
# Environment:
#   PLUGIN_ID      Marketplace plugin ID (default: 36165)
#   PUBLISH_TOKEN  JetBrains permanent token
#   PUBLISH_PROXY  optional curl proxy, for example socks5h://10.68.68.14:1080

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

PLUGIN_ID="${PLUGIN_ID:-36165}"
ENV_FILE="${ENV_FILE:-$ROOT/.env}"
DRY_RUN=0
ZIP=""

usage() {
    cat <<'EOF'
Usage: scripts/publish-marketplace.sh [--dry-run] [plugin.zip]

  --dry-run   validate the token, version and ZIP without uploading
  --env FILE  read PUBLISH_TOKEN from FILE instead of ./.env
  -h, --help  show this help

Without a ZIP argument, build/distributions/gitflow-navigator-<version>.zip
is used, where <version> comes from build.gradle.
EOF
}

while [ "$#" -gt 0 ]; do
    case "$1" in
        --dry-run) DRY_RUN=1 ;;
        --env)
            [ "$#" -ge 2 ] || { echo "--env needs a file" >&2; exit 2; }
            ENV_FILE="$2"
            shift
            ;;
        -h|--help) usage; exit 0 ;;
        -*) echo "unknown option: $1" >&2; usage >&2; exit 2 ;;
        *) ZIP="$1" ;;
    esac
    shift
done

if [ -z "${PUBLISH_TOKEN:-}" ] && [ -f "$ENV_FILE" ]; then
    # shellcheck disable=SC1090
    set -a
    . "$ENV_FILE"
    set +a
fi

if [ -z "${PUBLISH_TOKEN:-}" ]; then
    echo "PUBLISH_TOKEN is not set. Add it to $ENV_FILE or export it." >&2
    exit 1
fi

VERSION="$(sed -n "s/^version = '\([^']*\)'/\1/p" build.gradle | head -1)"
if [ -z "$VERSION" ]; then
    echo "cannot read version from build.gradle" >&2
    exit 1
fi

if [ -z "$ZIP" ]; then
    ZIP="build/distributions/gitflow-navigator-${VERSION}.zip"
fi
if [ ! -f "$ZIP" ]; then
    echo "plugin ZIP not found: $ZIP" >&2
    echo "run ./gradlew buildPlugin first" >&2
    exit 1
fi

CURL_ARGS=()
if [ -n "${PUBLISH_PROXY:-}" ]; then
    CURL_ARGS+=(--proxy "$PUBLISH_PROXY")
fi

echo "plugin:  $PLUGIN_ID"
echo "version: $VERSION"
echo "file:    $ZIP ($(wc -c < "$ZIP") bytes)"
if [ "$DRY_RUN" -eq 1 ]; then
    echo "dry run: not uploading"
    exit 0
fi

RESPONSE="$(mktemp)"
trap 'rm -f "$RESPONSE"' EXIT

HTTP_CODE="$(curl -sS "${CURL_ARGS[@]}" --retry 3 --retry-delay 2 --max-time 180 \
    -o "$RESPONSE" -w '%{http_code}' \
    -H "Authorization: Bearer $PUBLISH_TOKEN" \
    -F "pluginId=$PLUGIN_ID" \
    -F "file=@$ZIP" \
    "https://plugins.jetbrains.com/api/updates/upload")"

if [ "$HTTP_CODE" -lt 200 ] || [ "$HTTP_CODE" -ge 300 ]; then
    echo "upload failed: HTTP $HTTP_CODE" >&2
    sed -E 's/perm-[A-Za-z0-9._=/-]+/<token>/g' "$RESPONSE" | head -c 4000 >&2
    echo >&2
    exit 1
fi

python3 - "$RESPONSE" <<'PY'
import json
import sys

with open(sys.argv[1], encoding="utf-8") as fh:
    data = json.load(fh)

print(
    "uploaded: version={version} id={id} approve={approve} listed={listed} since={since}".format(
        version=data.get("version"),
        id=data.get("id"),
        approve=data.get("approve"),
        listed=data.get("listed"),
        since=data.get("since"),
    )
)
PY

echo "The version is now pending Marketplace moderation."
