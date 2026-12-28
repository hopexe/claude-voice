#!/bin/sh
# Usage: KEYSTORE=/path/to/key.jks KEYSTORE_PASS=... ./build.sh /path/to/android.jar
# Requires: aapt, javac, dalvik-exchange (dx), zipalign, apksigner, Android 6.0 (API 23) android.jar
set -e
: "${KEYSTORE:?path to the signing keystore is required}" "${KEYSTORE_PASS:?keystore password is required}"
export KEYSTORE_PASS
rm -rf b; mkdir -p b/g b/c
# -0 arsc: Android 11+ refuses to install an APK whose resources.arsc is compressed.
aapt package -f -m -0 arsc -J b/g -M AndroidManifest.xml -S res -I "$1" -F b/u.apk
javac -nowarn -source 8 -target 8 -encoding UTF-8 -bootclasspath "$1" -d b/c $(find src b/g -name '*.java')
dalvik-exchange --dex --min-sdk-version=26 --output=b/classes.dex b/c
(cd b && aapt add u.apk classes.dex)
zipalign -f 4 b/u.apk b/a.apk
apksigner sign --v4-signing-enabled false --ks "$KEYSTORE" --ks-pass env:KEYSTORE_PASS --out Claude-Voice.apk b/a.apk
rm -rf b
