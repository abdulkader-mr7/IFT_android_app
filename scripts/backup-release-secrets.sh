#!/usr/bin/env bash
set -euo pipefail

usage() {
    cat <<'USAGE'
Usage:
  scripts/backup-release-secrets.sh [output-zip-path]

Creates a password-protected zip backup containing:
  - release-keystore.properties
  - keystores/ift-release-upload.jks

If output-zip-path is omitted, the backup is written to:
  release-secrets-backups/ift-release-secrets-YYYYMMDD-HHMMSS.zip

The zip command will prompt for the backup password.
Keep that password somewhere separate from the cloud backup.
Use a strong, unique password for shared cloud storage.
USAGE
}

if [[ "${1:-}" == "-h" || "${1:-}" == "--help" ]]; then
    usage
    exit 0
fi

SCRIPT_DIR="$(CDPATH= cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(CDPATH= cd -- "$SCRIPT_DIR/.." && pwd)"
TIMESTAMP="$(date +%Y%m%d-%H%M%S)"
DEFAULT_BACKUP_DIR="$ROOT_DIR/release-secrets-backups"
OUTPUT_PATH="${1:-$DEFAULT_BACKUP_DIR/ift-release-secrets-$TIMESTAMP.zip}"

if [[ "$OUTPUT_PATH" != /* ]]; then
    OUTPUT_PATH="$PWD/$OUTPUT_PATH"
fi

FILES=(
    "release-keystore.properties"
    "keystores/ift-release-upload.jks"
)

for file in "${FILES[@]}"; do
    if [[ ! -f "$ROOT_DIR/$file" ]]; then
        echo "Missing required file: $file" >&2
        exit 1
    fi
done

if [[ -e "$OUTPUT_PATH" ]]; then
    echo "Backup already exists: $OUTPUT_PATH" >&2
    exit 1
fi

mkdir -p "$(dirname -- "$OUTPUT_PATH")"
umask 077

echo "Creating password-protected release secrets backup..."
(
    cd "$ROOT_DIR"
    zip -er "$OUTPUT_PATH" "${FILES[@]}"
)

chmod 600 "$OUTPUT_PATH"
echo "Backup created: $OUTPUT_PATH"
