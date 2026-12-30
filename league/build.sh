#!/bin/bash
set -eu
T=tools/android-15
SDK=tools/android-35/android.jar
mkdir -p out
if [ "${1:-}" != pack ];then bash compile.sh mobile/*.kt;fi
"$T/aapt2" compile --dir res -o out/resources.zip
"$T/aapt2" link -I "$SDK" --manifest AndroidManifest.xml -A assets -0 wav -o out/base.apk out/resources.zip
java -cp tools/dextool.jar com.android.tools.r8.D8 --min-api 26 --release --lib "$SDK" --output out out/game.jar tools/kotlin-stdlib.jar tools/okhttp.jar tools/okio.jar tools/annotations.jar
(cd out; zip -q base.apk classes*.dex)
"$T/zipalign" -f -p 4 out/base.apk out/aligned.apk
if [ ! -f tools/test.p12 ];then
 umask 077
 openssl rand -hex 20 > tools/test.pass
 keytool -genkeypair -keyalg RSA -keysize 2048 -validity 8500 -alias league -dname "CN=RIFTRUSH V45 Test" -keystore tools/test.p12 -storepass:file tools/test.pass
fi
"$T/apksigner" sign --ks tools/test.p12 --ks-pass file:tools/test.pass --out out/RIFTRUSH-V45.apk out/aligned.apk
"$T/apksigner" verify --verbose out/RIFTRUSH-V45.apk
"$T/zipalign" -c 4 out/RIFTRUSH-V45.apk
"$T/aapt" dump badging out/RIFTRUSH-V45.apk | head -15
sha256sum out/RIFTRUSH-V45.apk
