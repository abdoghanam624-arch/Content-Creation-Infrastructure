# Workflows — وصفات جاهزة

كل فولدر هنا **وصفة كاملة** (ملف شرح + سكربت جاهز). مش محتاج تفهم كل سطر — بس املأ الأسماء وشغّل.

## الترتيب المقترح لأول فيديو

```
01 → 02 → 03
```

| الوصفة | بتعمل إيه | تحتاج إيه |
| --- | --- | --- |
| [01-short-with-subtitles-and-logo](01-short-with-subtitles-and-logo/README.md) | فيديو رأسي ٩:١٦ + ترجمة عربية محروقة + لوجو | FFmpeg + ملف ترجمة `.srt` |
| [02-tts-and-audio-cleanup](02-tts-and-audio-cleanup/README.md) | تعليق صوتي من نص + تنضيف وظبط علو | Python + piper-tts + FFmpeg |
| [03-auto-subtitles](03-auto-subtitles/README.md) | توليد ترجمة `.srt` من صوت أو فيديو | Python + faster-whisper |

## إزاي تشغّل سكربت

### ويندوز
دوس دوبل كليك على ملف `.bat`، أو في PowerShell:
```powershell
cd Workflows\01-short-with-subtitles-and-logo
.\run.bat clip.mp4 logo.png subs.srt
```

### ماك / لينكس
```bash
cd Workflows/01-short-with-subtitles-and-logo
chmod +x run.sh
./run.sh clip.mp4 logo.png subs.srt
```

## قبل ما تبدأ
1. FFmpeg متثبت وبيشتغل: `ffmpeg -version`
2. خط عربي متثبت (Amiri أو Noto Naskh Arabic)
3. الملفات (الفيديو، اللوجو، الترجمة) في نفس الفولدر — أو اكتب مسارها كامل

## لو حصل خطأ
- `subtitles filter not found` ← نسخة FFmpeg بدون libass. نزّل نسخة Gyan (ويندوز) أو `apt install ffmpeg` كامل.
- `No such file or directory` ← المسار غلط. جرّب تحط الملفات في نفس فولدر السكربت.
- العربي طالع مربعات ← الخط مش متثبت. ثبّت Amiri وجرّب تاني.
- العربي مقطّع/مقلوب ← بتحرق النص بأداة مش libass. استخدم فلتر `subtitles` زي الوصفة.
