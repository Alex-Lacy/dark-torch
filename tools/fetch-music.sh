#!/usr/bin/env bash
# Fetches the Abaddon fight music and its source page, for checking the terms and converting to .ogg.
# Run by .github/workflows/music.yml (the site isn't reachable from every machine); the result is
# committed by hand to src/main/resources/assets/darktorch/sounds/music/abaddon.ogg.
set -euo pipefail
mkdir -p build/music && cd build/music
curl -fsSL -o page.html "http://scm.worthyofpraise.org/Song_Display-New.php?SID=64"
curl -fsSL -o source.mp3 "http://scm.worthyofpraise.org/MP3/MP3-HolyHolyHoly-Nicea-PianoOrgan-128-CAM.mp3"
# Every page the song page links to on the same site that looks like terms of use.
grep -oiE 'href="[^"]*(copyright|terms|permission|license|usage|about)[^"]*"' page.html | sed 's/href="//;s/"$//' | sort -u | head -5 | while read -r link; do
  case "$link" in http*) url="$link" ;; /*) url="http://scm.worthyofpraise.org$link" ;; *) url="http://scm.worthyofpraise.org/$link" ;; esac
  curl -fsSL -o "terms-$(echo "$link" | tr -c 'a-zA-Z0-9' '_' | cut -c1-40).html" "$url" || true
done
ffmpeg -loglevel error -y -i source.mp3 -vn -ac 2 -ar 44100 -c:a libvorbis -q:a 3 abaddon.ogg
ffprobe -loglevel error -show_entries format=duration -of csv=p=0 abaddon.ogg > duration.txt
ls -la
