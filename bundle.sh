#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${BUNDLETOOL:?Set BUNDLETOOL to the bundletool JAR}"
export PATH="${ANDROID_HOME:-}/build-tools/36.0.0:$PATH"
bash build.sh
dest=out/WidgetForge-2.2.1.aab
rm -rf out/module
mkdir -p out/module/{manifest,dex}
aapt2 convert --output-format proto -o out/proto.apk out/base.apk
unzip -oq out/proto.apk AndroidManifest.xml resources.pb 'res/*' -d out/module
mv out/module/AndroidManifest.xml out/module/manifest/
cp out/classes.dex out/module/dex/
(cd out/module && zip -qr - . > ../module.zip)
java -jar "$BUNDLETOOL" build-bundle --modules=out/module.zip --output="$dest" --overwrite
jarsigner -keystore "${KEYSTORE:-key.p12}" -storepass:env PASS "$dest" "${ALIAS:-widget}"
jarsigner -verify "$dest"
java -jar "$BUNDLETOOL" validate --bundle="$dest"
