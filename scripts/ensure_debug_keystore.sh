#!/usr/bin/env bash
# Ensure a valid debug.keystore exists for CI debug/instrumentation builds.
# Never touches permanent HayalOS release signing keystores.
set -euo pipefail

KEYSTORE="${1:-debug.keystore}"
BASE64_SRC="${2:-debug.keystore.base64}"
STORE_PASS="android"
KEY_ALIAS="androiddebugkey"
KEY_PASS="android"

is_valid_keystore() {
  [ -s "$KEYSTORE" ] && keytool -list -keystore "$KEYSTORE" -storepass "$STORE_PASS" -alias "$KEY_ALIAS" >/dev/null 2>&1
}

if is_valid_keystore; then
  echo "Using existing valid debug keystore: $KEYSTORE"
  exit 0
fi

if [ -f "$BASE64_SRC" ] && [ -s "$BASE64_SRC" ]; then
  echo "Restoring debug keystore from $BASE64_SRC..."
  rm -f "$KEYSTORE"
  if tr -d '[:space:]' < "$BASE64_SRC" | base64 --decode > "$KEYSTORE" && is_valid_keystore; then
    echo "Debug keystore restored and verified from $BASE64_SRC."
    exit 0
  fi
  echo "::warning::Restored debug keystore from $BASE64_SRC was invalid; regenerating fallback debug keystore."
  rm -f "$KEYSTORE"
fi

echo "Generating fresh fallback debug keystore: $KEYSTORE"
rm -f "$KEYSTORE"
keytool -genkeypair -noprompt \
  -keystore "$KEYSTORE" \
  -storetype PKCS12 \
  -storepass "$STORE_PASS" \
  -alias "$KEY_ALIAS" \
  -keypass "$KEY_PASS" \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -dname "CN=Android Debug,O=Android,C=US"

is_valid_keystore
echo "Fallback debug keystore generated and verified: $KEYSTORE"
