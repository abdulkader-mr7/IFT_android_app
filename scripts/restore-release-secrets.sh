#!/usr/bin/env bash
set -euo pipefail

usage() {
    cat <<'USAGE'
Usage:
  scripts/restore-release-secrets.sh [--force] path/to/ift-release-secrets.zip

Restores these release signing files from a password-protected backup zip:
  - release-keystore.properties
  - keystores/ift-release-upload.jks

The unzip command will prompt for the backup password.
Use --force to skip the overwrite confirmation.
USAGE
}

FORCE=0
ARCHIVE_PATH=""

for arg in "$@"; do
    case "$arg" in
        -h|--help)
            usage
            exit 0
            ;;
        --force)
            FORCE=1
            ;;
        *)
            if [[ -n "$ARCHIVE_PATH" ]]; then
                echo "Unexpected argument: $arg" >&2
                usage >&2
                exit 1
            fi
            ARCHIVE_PATH="$arg"
            ;;
    esac
done

if [[ -z "$ARCHIVE_PATH" ]]; then
    usage >&2
    exit 1
fi

if [[ "$ARCHIVE_PATH" != /* ]]; then
    ARCHIVE_PATH="$PWD/$ARCHIVE_PATH"
fi

if [[ ! -f "$ARCHIVE_PATH" ]]; then
    echo "Backup zip not found: $ARCHIVE_PATH" >&2
    exit 1
fi

SCRIPT_DIR="$(CDPATH= cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(CDPATH= cd -- "$SCRIPT_DIR/.." && pwd)"
TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT

TARGETS=(
    "release-keystore.properties"
    "keystores/ift-release-upload.jks"
)

echo "Validating backup paths..."
while IFS= read -r entry; do
    case "$entry" in
        ""|/*|..|../*|*/..|*/../*)
            echo "Backup contains an unsafe path: $entry" >&2
            exit 1
            ;;
    esac
done < <(unzip -Z1 "$ARCHIVE_PATH")

if [[ "$FORCE" -ne 1 ]]; then
    echo "This will overwrite local release signing files if they already exist:"
    for target in "${TARGETS[@]}"; do
        echo "  - $target"
    done
    read -r -p "Continue? [y/N] " answer
    case "$answer" in
        y|Y|yes|YES)
            ;;
        *)
            echo "Restore cancelled."
            exit 0
            ;;
    esac
fi

echo "Extracting backup..."
unzip "$ARCHIVE_PATH" -d "$TMP_DIR"

for target in "${TARGETS[@]}"; do
    if [[ ! -f "$TMP_DIR/$target" ]]; then
        echo "Backup is missing required file: $target" >&2
        exit 1
    fi
done

mkdir -p "$ROOT_DIR/keystores"
install -m 600 "$TMP_DIR/release-keystore.properties" "$ROOT_DIR/release-keystore.properties"
install -m 600 "$TMP_DIR/keystores/ift-release-upload.jks" "$ROOT_DIR/keystores/ift-release-upload.jks"

echo "Release signing files restored."
