# مرجع FFmpeg السريع (انسخ والصق)

## معلومات عن ملف
```bash
ffprobe -v error -show_entries stream=codec_type,codec_name,width,height,r_frame_rate,duration -of default=noprint_wrappers=1 input.mp4
```

## قص جزء معيّن (بدون إعادة ترميز — سريع جداً)
```bash
ffmpeg -ss 00:00:12 -to 00:00:45 -i input.mp4 -c copy cut.mp4
```
`-ss` قبل `-i` = أسرع. لو القص مش مظبوط بالظبط، حط `-ss` بعد `-i`.

## تحويل لأي مقاس
```bash
# 9:16 بكادر كامل (بيقص الجوانب)
ffmpeg -i input.mp4 -vf "scale=1080:1920:force_original_aspect_ratio=increase,crop=1080:1920,setsar=1" -c:a copy out.mp4

# 9:16 مع خلفية ضبابية (الفيديو كامل في النص — مناسب للفيديو الأفقي)
ffmpeg -i input.mp4 -filter_complex "[0:v]scale=1080:1920:force_original_aspect_ratio=increase,crop=1080:1920,gblur=sigma=25[bg];[0:v]scale=1080:-2[fg];[bg][fg]overlay=(W-w)/2:(H-h)/2" -c:a copy out.mp4

# 9:16 مع شريط أسود (بدون قص ولا ضبابية)
ffmpeg -i input.mp4 -vf "scale=1080:1920:force_original_aspect_ratio=decrease,pad=1080:1920:(ow-iw)/2:(oh-ih)/2:color=black" -c:a copy out.mp4

# مربع 1:1 للإنستجرام
ffmpeg -i input.mp4 -vf "scale=1080:1080:force_original_aspect_ratio=increase,crop=1080:1080" -c:a copy out.mp4
```

## استخراج الصوت
```bash
ffmpeg -i input.mp4 -vn -ar 48000 -ac 1 audio.wav     # WAV نضيف للمعالجة
ffmpeg -i input.mp4 -vn -b:a 192k audio.mp3           # MP3 صغير
```

## ضغط الفيديو (حجم أقل بجودة كويسة)
```bash
ffmpeg -i input.mp4 -c:v libx264 -preset slow -crf 23 -c:a aac -b:a 128k small.mp4
```
`-crf`: أقل = جودة أعلى وحجم أكبر. ١٨ ممتاز، ٢٣ كويس، ٢٨ مقبول.

## دمج أكتر من مقطع
```bash
# 1) اكتب أسماء الملفات في list.txt:
#    file 'part1.mp4'
#    file 'part2.mp4'
ffmpeg -f concat -safe 0 -i list.txt -c copy merged.mp4
```
لو الملفات بمقاسات مختلفة، أعد ترميزها بنفس الإعدادات الأول.

## سرعة الفيديو والصوت
```bash
# الفيديو والصوت أسرع 1.2x
ffmpeg -i input.mp4 -filter_complex "[0:v]setpts=PTS/1.2[v];[0:a]atempo=1.2[a]" -map "[v]" -map "[a]" fast.mp4

# الصوت أبطأ (بحد أقصى 0.5-2.0 في atempo الواحد)
ffmpeg -i input.mp4 -filter:a "atempo=0.9" -c:v copy slower.mp4
```

## إضافة لوجو (علامة مائية)
```bash
ffmpeg -i input.mp4 -i logo.png -filter_complex "[1:v]scale=140:-1[lg];[0:v][lg]overlay=W-w-40:60" -c:a copy with_logo.mp4
```

## إضافة موسيقى خلفية مع خفض الصوت الأصلي
```bash
ffmpeg -i voice.mp4 -i music.mp3 -filter_complex "[1:a]volume=0.15[m];[0:a][m]amix=inputs=2:duration=first:dropout_transition=2[a]" -map 0:v -map "[a]" -c:v copy mixed.mp4
```

## حرق الترجمة العربية (SRT)
```bash
ffmpeg -i input.mp4 -vf "subtitles=subs.srt:force_style='FontName=Amiri,FontSize=20,PrimaryColour=&H00FFFFFF,OutlineColour=&H00000000,BorderStyle=1,Outline=2,Shadow=1,Alignment=2,MarginV=150'" -c:v libx264 -crf 20 -c:a copy subbed.mp4
```
> على ويندوز، لو الملف في مسار فيه نقطتين، اكتب المسار هكذا: `subtitles='C\:/videos/subs.srt'`

## تحويل لـ GIF
```bash
ffmpeg -i input.mp4 -vf "fps=12,scale=480:-1:flags=lanczos" -loop 0 out.gif
```

## أول ٣ ثواني فقط (للمعاينة)
```bash
ffmpeg -i input.mp4 -t 3 -c copy preview.mp4
```

## نصائح
- دايماً ضيف `-y` لو مش عايز رسالة "الملف موجود، أستبدله؟".
- `-c copy` = بدون إعادة ترميز = سريع جداً وبدون فقدان جودة، بس مش بيشتغل مع الفلاتر.
- لو الأمر فشل، اقرأ **آخر ٥ سطور** في الرسالة — فيها السبب الحقيقي.
