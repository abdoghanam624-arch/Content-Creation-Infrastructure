# ٠١ — فيديو رأسي ٩:١٦ + ترجمة عربية + لوجو

بتاخد مقطع خام، وتطلع فيديو جاهز للنشر: ١٠٨٠×١٩٢٠، فيه اللوجو فوق يمين، والترجمة العربية محروقة في النص تحت.

## الملفات المطلوبة

| الملف | إيه هو |
| --- | --- |
| `clip.mp4` | الفيديو الخام (أي مقاس، الأفقي بيتم قصّه) |
| `logo.png` | اللوجو بخلفية شفافة (PNG) |
| `subs.srt` | ملف الترجمة (تجيبه من وصفة ٠٣) |

## التشغيل

### ويندوز
```bat
run.bat clip.mp4 logo.png subs.srt
```

### ماك / لينكس
```bash
chmod +x run.sh
./run.sh clip.mp4 logo.png subs.srt
```

الناتج: `output_short.mp4`

## لو عايز تغيّر حاجة

| عايز إيه | غيّر إيه |
| --- | --- |
| خط تاني | `set FONT=Cairo` (ويندوز) أو `FONT=Cairo ./run.sh ...` |
| اللوجو أكبر/أصغر | `scale=160:-1` ← غيّر ١٦٠ |
| اللوجو مكان تاني | `overlay=W-w-40:60` ← `W-w-40` = يمين، `60` = من فوق. تحت يمين: `overlay=W-w-40:H-h-60` |
| الترجمة أعلى/أوطى | `MarginV=150` ← كبّر الرقم ترفع الترجمة |
| حجم خط الترجمة | `FontSize=20` |
| جودة أعلى | `-crf 20` ← جرّب ١٨ (أكبر حجماً) |
| كادر بخلفية ضبابية بدل القص | شوف `ffmpeg-cheatsheet.md` في `Video_Automation/` |

## الأمر الأساسي (لو حابب تشغّله بإيدك)

```bash
ffmpeg -y -i clip.mp4 -i logo.png -filter_complex "[0:v]scale=1080:1920:force_original_aspect_ratio=increase,crop=1080:1920,setsar=1[base];[1:v]scale=160:-1[logo];[base][logo]overlay=W-w-40:60[v0];[v0]subtitles=subs.srt:force_style='FontName=Amiri,FontSize=20,PrimaryColour=&H00FFFFFF,OutlineColour=&H00000000,BorderStyle=1,Outline=2,Shadow=1,Alignment=2,MarginV=150'[v]" -map "[v]" -map 0:a? -c:v libx264 -preset medium -crf 20 -pix_fmt yuv420p -c:a aac -b:a 192k -movflags +faststart output_short.mp4
```

## شرح الأجزاء (سطر بسطر)

- `scale=1080:1920:force_original_aspect_ratio=increase` — كبّر الفيديو لحد ما يغطي ١٠٨٠×١٩٢٠ (بيطلع أجزاء برة الكادر).
- `crop=1080:1920` — اقطع الزيادة، فالنتيجة كادر كامل بدون حدود سوداء.
- `setsar=1` — يظبط نسبة البكسل (بيمنع شدّ الصورة على تيك توك).
- `[1:v]scale=160:-1[logo]` — اللوجو عرضه ١٦٠ بكسل والطول أوتوماتيك.
- `overlay=W-w-40:60` — حط اللوجو فوق يمين بمسافة ٤٠ بكسل من اليمين و٦٠ من فوق.
- `subtitles=subs.srt:force_style='...'` — احرق الترجمة بخط عربي وحدود سوداء.
- `-map 0:a?` — خد الصوت الأصلي لو موجود (علامة `?` معناها: لو مفيش صوت، كمّل من غيره).
- `-pix_fmt yuv420p` — تنسيق بيكسل متوافق مع كل المنصات.
- `-movflags +faststart` — يخلي الفيديو يبدأ يشتغل قبل ما يتحمّل كله.
