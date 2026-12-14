# الثمبنيل: العنوان العربي على الصورة (طريقة مضمونة)

## المشكلة
لو كتبت العربي بأداة عادية زي `drawtext` في FFmpeg، الحروف تطلع **مقطّعة ومقلوبة** (لأن الأداة مش بتوصل الحروف). الحل: نستخدم فلتر `subtitles` اللي بيقرأ ملف `.ass` وبيرسم العربي صح (حروف متصلة + من اليمين لليسار).

## الخطوات

### ١. جهّز الخلفية ١٠٨٠×١٩٢٠
```bash
ffmpeg -y -i raw_photo.jpg -vf "scale=1080:1920:force_original_aspect_ratio=increase,crop=1080:1920" bg.png
```
(أو اعمل خلفية سادة: `ffmpeg -f lavfi -i color=c=0x101820:s=1080x1920:d=1 -frames:v 1 bg.png`)

### ٢. اكتب العنوان في ملف `title.ass`
احفظ الملف باسم `title.ass` جنب الصورة، وغيّر آخر سطر بس:

```
[Script Info]
ScriptType: v4.00+
PlayResX: 1080
PlayResY: 1920
WrapStyle: 0

[V4+ Styles]
Format: Name, Fontname, Fontsize, PrimaryColour, SecondaryColour, OutlineColour, BackColour, Bold, Italic, Underline, StrikeOut, ScaleX, ScaleY, Spacing, Angle, BorderStyle, Outline, Shadow, Alignment, MarginL, MarginR, MarginV, Encoding
Style: Title,Amiri,120,&H00FFFFFF,&H000000FF,&H00000000,&H80000000,-1,0,0,0,100,100,0,0,1,8,4,8,60,60,120,1

[Events]
Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
Dialogue: 0,0:00:00.00,0:00:10.00,Title,,0,0,0,,اكتب عنوان الفيديو هنا
```

### ٣. احرق العنوان على الصورة
```bash
ffmpeg -y -i bg.png -vf "subtitles=title.ass" -frames:v 1 thumbnail.png
```

## شرح الإعدادات (اللي بتغيّر شكل الخط)

| الإعداد | معناه |
| --- | --- |
| `Fontname` | اسم الخط المتثبت على جهازك (`Amiri` أو `Noto Naskh Arabic` أو `Cairo`) |
| `Fontsize` | حجم الخط. ١٢٠ مناسب لعنوان من ٣-٥ كلمات |
| `Bold` | `-1` = عريض، `0` = عادي |
| `PrimaryColour` | لون النص بصيغة `&HAABBGGRR` (الأبيض = `&H00FFFFFF`) |
| `Outline` | سُمك الحدود السوداء حول النص — بيخلي النص مقروء على أي خلفية |
| `Shadow` | ظل خفيف تحت النص |
| `Alignment` | `8` = أعلى الشاشة في النص، `5` = في النص بالظبط، `2` = تحت |
| `MarginV` | المسافة من الحافة (بالـ alignment اللي فوق) |

**ألوان جاهزة:** أصفر `&H0000FFFF` — أحمر `&H000000FF` — أسود `&H00000000` — أبيض `&H00FFFFFF`.

## قواعد ثمبنيل بتفرق فعلاً

1. **٣ كلمات كفاية.** "ليه كليتك بتتعب؟" أقوى من جملة كاملة.
2. **تباين عالي.** نص أبيض/أصفر + حدود سوداء = مقروء على أي خلفية.
3. **وش قريب من الكاميرا** لو الفيديو فيه شخص — الوش بيسحب العين.
4. **شكل واحد ثابت** لكل فيديوهاتك (نفس الخط، نفس المكان) عشان الناس تعرفك من الثمبنيل.
5. **متكتبش نفس كلام العنوان.** الثمبنيل يكمل العنوان، مش يكرره.
6. **شوفه بحجم صغير.** صغّر الصورة لأصغر من كف إيدك — لو مش مقروء، كبّر الخط وقلّل الكلام.

## بديل بدون أوامر
GIMP أو Canva المجاني: اكتب العربي عادي، صدّر ١٠٨٠×١٩٢٠. الطريقة دي أسرع لو بتعمل ثمبنيل واحد كل يوم. الأوامر هنا للحاجة المتكررة أو الدفعات.
