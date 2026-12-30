set -e
DEST=out/desk.jar bash compile.sh desktop/*.kt
java -Djava.awt.headless=true -cp 'out/desk.jar:tools/kotlin-stdlib.jar:tools/okio.jar:tools/okhttp.jar' rush.PreviewKt
if [ "${1:-}" = reel ];then
 java -Djava.awt.headless=true -cp 'out/desk.jar:tools/kotlin-stdlib.jar:tools/okio.jar:tools/okhttp.jar' rush.ReelKt
 ffmpeg -v error -y -framerate 15 -i out/reel/%03d.png -c:v libwebp_anim -quality 62 -loop 0 -compression_level 3 out/play.webp
fi
