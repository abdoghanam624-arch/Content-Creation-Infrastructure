#!/usr/bin/env bash
# ============================================================
# ٠١ — فيديو رأسي ٩:١٦ + ترجمة عربية محروقة + لوجو
# الاستخدام:  ./run.sh clip.mp4 logo.png subs.srt [output.mp4]
# ============================================================
set -euo pipefail

CLIP="${1:-clip.mp4}"
LOGO="${2:-logo.png}"
SUBS="${3:-subs.srt}"
OUT="${4:-output_short.mp4}"
FONT="${FONT:-Amiri}"          # اسم الخط المتثبت على جهازك
LOGO_WIDTH="${LOGO_WIDTH:-160}" # عرض اللوجو بالبكسل

# تأكد إن الملفات موجودة قبل ما نبدأ
for f in "$CLIP" "$LOGO" "$SUBS"; do
  if [ ! -f "$f" ]; then
    echo "خطأ: الملف مش موجود -> $f"
    exit 1
  fi
done

echo "بشتغل على: $CLIP  (خط الترجمة: $FONT)"

ffmpeg -y -i "$CLIP" -i "$LOGO" \
  -filter_complex "\
[0:v]scale=1080:1920:force_original_aspect_ratio=increase,crop=1080:1920,setsar=1[base];\
[1:v]scale=${LOGO_WIDTH}:-1[logo];\
[base][logo]overlay=W-w-40:60[v0];\
[v0]subtitles=${SUBS}:force_style='FontName=${FONT},FontSize=20,PrimaryColour=&H00FFFFFF,OutlineColour=&H00000000,BorderStyle=1,Outline=2,Shadow=1,Alignment=2,MarginV=150'[v]" \
  -map "[v]" -map 0:a? \
  -c:v libx264 -preset medium -crf 20 -pix_fmt yuv420p \
  -c:a aac -b:a 192k -movflags +faststart \
  "$OUT"

echo "خلص ✔  الناتج: $OUT"
