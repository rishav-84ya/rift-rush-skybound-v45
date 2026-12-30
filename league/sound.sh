set -e
for i in 0 1 2 3 4 5; do
 hz=(1300 105 620 540 1230 315)
 seconds=(0.06 0.53 0.28 0.22 0.17 0.29)
 d=${seconds[$i]}
 ffmpeg -loglevel error -y -f lavfi -i "anoisesrc=color=white:duration=$d:r=24000:seed=$((i+83))" -f lavfi -i "sine=frequency=${hz[$i]}:duration=$d:sample_rate=24000" -filter_complex "[0]lowpass=f=${hz[$i]},volume=4[a];[a][1]amix=inputs=2:weights='1 0.85',afade=t=out:d=$d:curve=qua,alimiter=limit=0.86" -ac 1 assets/sound$i.wav
done
