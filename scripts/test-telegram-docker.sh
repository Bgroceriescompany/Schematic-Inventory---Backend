#!/usr/bin/env bash
# Run from Mapping-Backend. Remaining arguments are Docker Compose global options.
# Example: bash scripts/test-telegram-docker.sh backend -f compose.yaml
set -euo pipefail
service="${1:-backend}"
if (( $# )); then shift; fi
docker compose "$@" exec -T "$service" sh -s <<'CONTAINER'
set -eu
if [ "${TELEGRAM_ENABLED:-false}" != true ]; then
  echo 'FAIL: TELEGRAM_ENABLED must be true in the running container.' >&2
  exit 1
fi
if [ "${TELEGRAM_ACTIVITY_ENABLED:-true}" != true ]; then
  echo 'FAIL: TELEGRAM_ACTIVITY_ENABLED must be true in the running container.' >&2
  exit 1
fi
if [ -z "${TELEGRAM_BOT_TOKEN:-}" ] || [ -z "${TELEGRAM_CHAT_ID:-}" ]; then
  echo 'FAIL: TELEGRAM_BOT_TOKEN or TELEGRAM_CHAT_ID is missing in the running container.' >&2
  exit 1
fi
# Reject quote/newline characters before constructing curl configuration.
case "$TELEGRAM_BOT_TOKEN" in *[!A-Za-z0-9:_-]*) echo 'FAIL: Invalid token format.' >&2; exit 1;; esac
case "$TELEGRAM_CHAT_ID" in *[!A-Za-z0-9_@-]*) echo 'FAIL: Invalid chat ID format.' >&2; exit 1;; esac
command -v curl >/dev/null || { echo 'FAIL: curl is missing from the backend image.' >&2; exit 1; }
tg_result=$(mktemp)
trap 'rm -f "$tg_result"' EXIT
telegram_call() {
  tg_method="$1"
  shift
  # Keep the token out of command arguments and error output.
  if ! printf 'url = "https://api.telegram.org/bot%s/%s"\n' "$TELEGRAM_BOT_TOKEN" "$tg_method" |
    curl --config - --silent --connect-timeout 5 --max-time 25 --request POST "$@" --output "$tg_result"; then
    echo 'FAIL: Cannot reach Telegram from inside the backend container (check DNS, HTTPS and outbound firewall).' >&2
    exit 1
  fi
  if ! grep -Eq '"ok"[[:space:]]*:[[:space:]]*true' "$tg_result"; then
    # Telegram descriptions are useful without displaying message/chat content or token URLs.
    tg_description=$(sed -n 's/.*"description"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p' "$tg_result")
    printf 'FAIL: Telegram %s rejected: %s\n' "$tg_method" "${tg_description:-unexpected response}" >&2
    exit 1
  fi
  printf 'PASS: Telegram %s\n' "$tg_method"
}
telegram_call getMe
telegram_call getChat --data-urlencode "chat_id=$TELEGRAM_CHAT_ID"
telegram_call sendMessage --data-urlencode "chat_id=$TELEGRAM_CHAT_ID" \
  --data-urlencode 'text=TEST ONLY - BGroceries Ubuntu Docker Telegram delivery works. No store records changed.'
CONTAINER
