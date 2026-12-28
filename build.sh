#!/bin/sh
# Baut Ringlicht.apk ohne Gradle. Benötigt: JDK, aapt, dx (oder dalvik-exchange), zipalign, apksigner, android.jar
set -eu
cd "$(dirname "$0")"
ANDROID_JAR="${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}"
DX="${DX:-$(command -v dalvik-exchange || command -v dx)}"
KEYSTORE="${KEYSTORE:-debug.jks}"; KEYPASS="${KEYPASS:-android}"
rm -rf build; mkdir -p build/classes
javac -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath "$ANDROID_JAR" -d build/classes src/de/ringlicht/*.java
"$DX" --dex --min-sdk-version=26 --output=build/classes.dex build/classes
aapt package -f -M AndroidManifest.xml -S res -I "$ANDROID_JAR" --min-sdk-version 26 --target-sdk-version 30 -F build/unsigned.apk
(cd build && zip -q unsigned.apk classes.dex)
zipalign -f 4 build/unsigned.apk build/aligned.apk
[ -f "$KEYSTORE" ] || keytool -genkeypair -keystore "$KEYSTORE" -storepass "$KEYPASS" -keypass "$KEYPASS" -alias a -keyalg RSA -keysize 2048 -validity 10000 -dname CN=Ringlicht
apksigner sign --ks "$KEYSTORE" --ks-pass "pass:$KEYPASS" --out build/Ringlicht.apk build/aligned.apk
apksigner verify build/Ringlicht.apk
echo "Fertig: build/Ringlicht.apk"
