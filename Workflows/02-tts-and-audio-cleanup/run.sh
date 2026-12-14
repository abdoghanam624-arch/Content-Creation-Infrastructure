#!/usr/bin/env bash
# ============================================================
#  ٠٢ — تعليق صوتي من نص + تنضيف وظبط علو الصوت
#  الاستخدام:  ./run.sh script.txt [voice] [output.mp3]
# ============================================================
set -euo pipefail

TEXT_FILE="${1:-script.txt}"
VOICE="${2:-ar_JO-kareem-medium}"
RAW="narration_raw.wav"
OUT="${3:-narration_clean.mp3}"

if [ ! -f "$TEXT_FILE" ]; then
  echo "خطأ: ملف النص مش موجود -> $TEXT_FILE"
  exit 1
fi

# ١. نزّل الصوت لو مش موجود (لو موجود، الأمر بيكمّل عادي)
echo ">> بتأكد من وجود الصوت: $VOICE"
python3 -m piper_tts.download_voices "$VOICE" || true

# ٢. حوّل النص لكلام (بنحوّل الأسطر لمسافة عشان النطق يبقى متصل)
TEXT="$(tr '\n' ' ' < "$TEXT_FILE")"
echo ">> بتوليد الكلام..."
python3 -m piper_tts -m "$VOICE" -f "$RAW" --sentence-silence 0.25 -- "$TEXT"

# ٣. تنضيف وظبط الصوت
echo ">> بتنضيف الصوت..."
ffmpeg -y -i "$RAW" \
  -af "highpass=f=85,lowpass=f=12000,afftdn=nf=-25,loudnorm=I=-16:TP=-1.5:LRA=11" \
  -ar 48000 -b:a 192k "$OUT"

echo "خلص ✔  الناتج: $OUT  (الخام: $RAW)"
