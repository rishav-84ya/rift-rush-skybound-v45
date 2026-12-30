#!/bin/bash
set -eu
mkdir -p out tools assets
unzip -qo ../dist45/RIFTRUSH-V45.apk 'assets/*'
cd tools
fetch(){ curl -fsSL --retry 2 --max-time 150 "$1" -o "$2" && ls -lh "$2" || echo "failed $2"; }
fetch https://dl.google.com/android/repository/build-tools_r35_linux.zip build.zip &
fetch https://dl.google.com/android/repository/platform-35_r02.zip platform.zip &
fetch https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/kotlin-compiler-embeddable/2.1.20/kotlin-compiler-embeddable-2.1.20.jar compiler.jar &
for m in kotlin-stdlib kotlin-script-runtime kotlin-daemon-embeddable; do fetch https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/$m/2.1.20/$m-2.1.20.jar "$m.jar" & done
fetch https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/kotlin-reflect/1.6.10/kotlin-reflect-1.6.10.jar reflect.jar &
fetch https://repo.maven.apache.org/maven2/org/jetbrains/kotlinx/kotlinx-coroutines-core-jvm/1.8.0/kotlinx-coroutines-core-jvm-1.8.0.jar coroutine.jar &
fetch https://repo.maven.apache.org/maven2/org/jetbrains/annotations/13.0/annotations-13.0.jar annotations.jar &
fetch https://repo.maven.apache.org/maven2/org/jetbrains/intellij/deps/trove4j/1.0.20200330/trove4j-1.0.20200330.jar trove.jar &
wait
curl -fsSL --retry 2 https://repo.maven.apache.org/maven2/com/squareup/okhttp3/okhttp/3.14.9/okhttp-3.14.9.jar -o okhttp.jar &
curl -fsSL --retry 2 https://repo.maven.apache.org/maven2/com/squareup/okio/okio/1.17.2/okio-1.17.2.jar -o okio.jar &
wait
unzip -qo platform.zip android-35/android.jar
unzip -qo build.zip
chmod +x android-15/{aapt*,d8,zipalign,apksigner}
curl -fsSL --retry 2 https://dl.google.com/dl/android/maven2/com/android/tools/r8/8.9.35/r8-8.9.35.jar -o dextool.jar
echo '204b2fc2b0f4e888dc0ef748b58090def1bf4185068d36abbb94841dbc7107a8  dextool.jar' | sha256sum -c -
