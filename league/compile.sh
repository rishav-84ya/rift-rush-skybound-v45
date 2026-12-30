#!/bin/bash
set -eu
mkdir -p out
CP=tools/kotlin-stdlib.jar:tools/okhttp.jar:tools/okio.jar
java -Xmx1700m -cp 'tools/*' org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -jvm-target 1.8 -classpath "$CP:tools/android-35/android.jar" -d "${DEST:-out/game.jar}" src/*.kt "$@"
