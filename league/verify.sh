set -e
cp=out/desk.jar:tools/kotlin-stdlib.jar:tools/okio.jar:tools/okhttp.jar
java -cp 'tools/*' org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -classpath "$cp" -d out/verify.jar Verify.kt
java -cp "out/verify.jar:$cp" rush.VerifyKt
