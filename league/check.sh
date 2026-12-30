set -eu
DEST=out/desk.jar bash compile.sh desktop/*.kt
java -Djava.awt.headless=true -cp 'out/desk.jar:tools/kotlin-stdlib.jar:tools/okio.jar:tools/okhttp.jar' rush.ChecksKt
