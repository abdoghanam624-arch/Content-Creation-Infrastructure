# Visuals — الصور والثمبنيل والرسومات

الفولدر ده مسؤول عن كل حاجة بتتشاف: صورة الخلفية، الثمبنيل، الصور التوضيحية، والرسومات المتحركة.

## الأدوات (كلها مجانية ومفتوحة المصدر)

| الأداة | GitHub | الترخيص | ⭐ | آخر نشاط | بتعمل إيه | امتى تستخدمها |
| --- | --- | --- | --- | --- | --- | --- |
| **ComfyUI** | https://github.com/Comfy-Org/ComfyUI | GPL-3.0 | ~151k | 2026 | توليد صور/فيديو بعُقد بتربطها ببعض | عايز تحكم كامل وتشغيل سريع (محتاج GPU) |
| **Stable Diffusion WebUI** | https://github.com/AUTOMATIC1111/stable-diffusion-webui | AGPL-3.0 | ~165k | 2026 | واجهة ويب كلاسيكية لتوليد الصور | أسهل بداية لو عايز واجهة جاهزة |
| **diffusers** | https://github.com/huggingface/diffusers | Apache-2.0 | ~35k | 2026 | مكتبة بايثون لموديلات توليد الصور | عايز تولّد صور من داخل سكربت |
| **rembg** | https://github.com/danielgatis/rembg | MIT | ~26k | 2026 | يشيل خلفية صورة بأمر واحد | تفصل صورتك عن الخلفية للثمبنيل |
| **backgroundremover** | https://github.com/nadermx/backgroundremover | MIT | ~8.2k | 2026 | شيل خلفية من **صورة أو فيديو** | عايز تشيل خلفية مقطع فيديو |
| **Upscayl** | https://github.com/upscayl/upscayl | AGPL-3.0 | ~54k | 2026 | يكبّر الصورة بدون ما تتبكسل | صورة قديمة أو صغيرة وعايزها 1080p |
| **ImageMagick** | https://github.com/ImageMagick/ImageMagick | ImageMagick License (متوافق مع Apache-2.0) | ~18k | 2026 | معالجة صور بأوامر: قص، مقاس، دمج، ضغط | شغل دفعات (١٠٠ صورة مرة واحدة) |
| **Pillow** | https://github.com/python-pillow/Pillow | MIT-CMU | ~14k | 2026 | مكتبة الصور الأساسية في بايثون | تكتب سكربت يعالج صور |
| **GIMP** | https://github.com/GNOME/gimp | GPL-3.0 | ~6.7k | 2026 | محرر صور بواجهة كاملة (زي فوتوشوب) | تعديل يدوي دقيق لثمبنيل |
| **Manim** | https://github.com/ManimCommunity/manim | MIT | ~44k | 2026 | رسومات متحركة بالكود (زي فيديوهات الشرح الرياضي) | تشرح فكرة بخطوط وأسهم متحركة |

> **GIMP على GitHub**: ده مرآة (mirror) رسمية للكود. التحميل للاستخدام من [gimp.org](https://www.gimp.org).

## إزاي تشيل خلفية صورة في ٣٠ ثانية

```bash
pip install "rembg[cli]"
rembg i my_photo.jpg photo_no_bg.png
```
لو محتاج شيل خلفية من فيديو:
```bash
pip install backgroundremover
backgroundremover -i input.mp4 -mk -o output.mp4
```

## إزاي تكبّر صورة صغيرة

Upscayl (واجهة رسومية، أسهل): نزّله من صفحة الإصدارات، اختار الصورة، اختار موديل `upscayl-standard-4x`، وابدأ.

بأوامر (بديل سريع بدون تنزيل برنامج):
```bash
# ImageMagick — تكبير 2x بجودة معقولة (مش ذكاء اصطناعي)
magick input.jpg -resize 200% -sharpen 0x1 output.jpg
```

## إزاي تعمل ثمبنيل احترافي

شوف [`thumbnail-guide.md`](thumbnail-guide.md) — فيه طريقة كتابة العنوان العربي على الصورة بشكل صح (حروف متصلة واتجاه من اليمين لليسار) بأمر واحد.

## ملاحظات صريحة

- **توليد الصور بالذكاء الاصطناعي محتاج كارت شاشة.** على المعالج، صورة واحدة ممكن تاخد ١٠-٢٠ دقيقة. لو جهازك ضعيف، استخدم صور من موبايلك + rembg + عنوان مكتوب، والنتيجة غالباً أحسن للثمبنيل.
- **الترخيص بيهمك لو هتستخدم تجارياً.** بعض موديلات الصور ممنوعة تجارياً. راجع صفحة الموديل على Hugging Face.
- **الوجوه والأيدي** لسه أصعب حاجة في التوليد. متضيّعش وقت في محاولة إصلاحها، صوّر بنفسك.
