#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
jar=${jar:-${ANDROID_HOME:-}/platforms/android-36/android.jar}
export PATH="${ANDROID_HOME:-}/build-tools/36.0.0:$PATH"
: "${PASS:?Set PASS for the signing key}"
key=${KEYSTORE:-key.p12}
rm -rf out/classes
mkdir -p out/classes
aapt2 compile --dir res -o out/r.zip
aapt2 link -I "$jar" --manifest AndroidManifest.xml --java out -o out/base.apk out/r.zip
javac -encoding UTF-8 --release 8 -classpath "$jar" -d out/classes src/*.java out/cz/krovak/widgetforge/R.java
d8 --min-api 34 --lib "$jar" --output out out/classes/cz/krovak/widgetforge/*.class
zip -j out/base.apk out/classes.dex
zipalign -f 4 out/base.apk out/aligned.apk
apksigner sign --ks "$key" --ks-pass env:PASS --out out/WidgetForge-2.3.1.apk out/aligned.apk
apksigner verify --verbose out/WidgetForge-2.3.1.apk
