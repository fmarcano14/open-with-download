#!/bin/bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

T="${ANDROID_TOOLS_ROOT:-/home/box/tools}"
BT="${ANDROID_BUILD_TOOLS:-$T/sdk/build-tools/34.0.0}"
AJ="${ANDROID_JAR:-$T/sdk/platforms/android-34/android.jar}"
export JAVA_HOME="${JAVA_HOME:-$T/jdk-17.0.20.1+1}"
export PATH="$JAVA_HOME/bin:$PATH"

KEYSTORE="${KEYSTORE_PATH:-/home/box/keystores/open-with-download-release.jks}"
KEYSTORE_ENV="${KEYSTORE_ENV_PATH:-/home/box/keystores/open-with-download-release.env}"
OUT_APK="$SCRIPT_DIR/open-with-download-v1.0.0.apk"

if [ ! -f "$KEYSTORE" ]; then
    echo "Error: release keystore not found at $KEYSTORE" >&2
    exit 1
fi
if [ ! -f "$KEYSTORE_ENV" ]; then
    echo "Error: release keystore env file not found at $KEYSTORE_ENV" >&2
    exit 1
fi

set -a
# shellcheck disable=SC1090
source "$KEYSTORE_ENV"
set +a

if [ -z "${KEY_ALIAS:-}" ] || [ -z "${STORE_PASS:-}" ] || [ -z "${KEY_PASS:-}" ]; then
    echo "Error: KEY_ALIAS, STORE_PASS, and KEY_PASS must be set in $KEYSTORE_ENV" >&2
    exit 1
fi

python3 make_icon.py

rm -rf build-tmp
mkdir -p build-tmp/gen build-tmp/cls build-tmp/dex

"$BT/aapt2" compile --dir res -o build-tmp/res.zip
"$BT/aapt2" link \
    -I "$AJ" \
    --manifest AndroidManifest.xml \
    -o build-tmp/base.apk \
    --java build-tmp/gen \
    build-tmp/res.zip

javac -source 8 -target 8 -cp "$AJ" -d build-tmp/cls $(find src build-tmp/gen -name '*.java')
"$BT/d8" --lib "$AJ" --min-api 26 --output build-tmp/dex $(find build-tmp/cls -name '*.class')

cp build-tmp/base.apk build-tmp/u.apk
(cd build-tmp/dex && "$BT/aapt" add ../u.apk classes.dex >/dev/null)
"$BT/zipalign" -f 4 build-tmp/u.apk build-tmp/a.apk

"$BT/apksigner" sign \
    --ks "$KEYSTORE" \
    --ks-key-alias "$KEY_ALIAS" \
    --ks-pass "env:STORE_PASS" \
    --key-pass "env:KEY_PASS" \
    --out "$OUT_APK" \
    build-tmp/a.apk

echo "Built $OUT_APK"
ls -la "$OUT_APK"
