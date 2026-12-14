# ٠٢ — تعليق صوتي من نص + تنضيف وظبط الصوت

بتاخد ملف نص عربي، تطلع ملف صوت نضيف جاهز للمونتاج.

## الملفات المطلوبة

| الملف | إيه هو |
| --- | --- |
| `script.txt` | النص اللي هيتقال (سطر لكل جملة) |
| `narration_raw.wav` | بيتولّد تلقائياً من السكربت |
| `narration_clean.mp3` | الناتج النهائي |

## التشغيل

### ويندوز
```bat
run.bat script.txt
```

### ماك / لينكس
```bash
chmod +x run.sh
./run.sh script.txt
```

## إيه اللي بيحصل جوه

1. **تنزيل الصوت** (مرة واحدة): `python -m piper_tts.download_voices ar_JO-kareem-medium`
2. **توليد الكلام** من `script.txt` → `narration_raw.wav`
3. **تنضيف الصوت** بـ FFmpeg:
   - `highpass=f=85` يشيل الهدير الواطي
   - `lowpass=f=12000` يشيل الصفير
   - `afftdn=nf=-25` يشيل ضوضاء الخلفية
   - `loudnorm=I=-16` يظبط العلو لمستوى المنصات
4. **تصدير** MP3 بجودة ١٩٢ كيلو.

## تغييرات سريعة

| عايز إيه | غيّر إيه |
| --- | --- |
| صوت تاني | `run.sh script.txt ar_JO-clartts-medium` |
| وقفة أطول بين الجمل | `--sentence-silence 0.4` جوه السكربت |
| صوت أعلى/أوطى | `loudnorm=I=-14` (أعلى) أو `-18` (أوطى) |
| تنضيف أقوى | ثبّت DeepFilterNet واستخدم `deep-filter` (شوف `Audio/cleanup-audio.md`) |
| صيغة WAV بدل MP3 | غيّر اسم الناتج لـ `.wav` واشيل `-b:a 192k` |

## قبل ما تبدأ
```bash
pip install piper-tts
```
ويكون FFmpeg متثبت (`ffmpeg -version`).

## لو الصوت مش عاجبك
جرّب Chatterbox أو Habibi-TTS — شوف [`Audio/tts-arabic.md`](../../Audio/tts-arabic.md). التوليد بياخد وقت أطول بس الصوت أطبيعي.
