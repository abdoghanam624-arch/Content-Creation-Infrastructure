# Video_Automation — تجميع وتحرير الفيديو

هنا القلب: الأدوات اللي بتقص وتركّب وتحرق الترجمة وتضيف اللوجو.

## الأدوات (كلها مجانية ومفتوحة المصدر)

| الأداة | GitHub | الترخيص | ⭐ | آخر نشاط | بتعمل إيه | امتى تستخدمها |
| --- | --- | --- | --- | --- | --- | --- |
| **FFmpeg** | https://github.com/FFmpeg/FFmpeg | LGPL-2.1+ / GPL-2.0 (حسب البناء) | ~69k | 2026 | المحرك الأساسي: قص، دمج، ترجمة، تحويل، تسريع | كل حاجة تقريباً — أهم أداة في المستودع |
| **MoviePy** | https://github.com/Zulko/moviepy | MIT | ~15k | 2026 | تحرير فيديو من بايثون | عايز منطق معقّد (قص حسب الترجمة، مونتاج آلي) |
| **auto-editor** | https://github.com/WyattBlue/auto-editor | Unlicense | ~6.4k | 2026 | يقص السكتات والوقت الميت أوتوماتيك | فيديو طويل وعايز تشيل الصمت بسرعة |
| **LosslessCut** | https://github.com/mifi/lossless-cut | GPL-2.0 | ~47k | 2026 | قص سريع بدون إعادة ترميز (بدون فقدان جودة) | تختار أفضل ٣٠ ثانية من مقطع طويل |
| **Subtitle Edit** | https://github.com/SubtitleEdit/subtitleedit | MIT | ~15k | 2026 | محرر ترجمة كامل (مراجعة، مزامنة، تصحيح) | مراجعة ترجمة Whisper قبل النشر |
| **Kdenlive** | https://github.com/KDE/kdenlive | GPL-3.0 | ~6.3k | 2026 | محرر فيديو بواجهة كاملة | مونتاج يدوي مع مؤثرات |
| **OpenCV** | https://github.com/opencv/opencv | Apache-2.0 | ~92k | 2026 | قراءة وتعديل فريمات الفيديو برمجياً | معالجة متقدمة (تتبع، تحليل مشاهد) |

## ملاحظة عن MoviePy
النسخة ٢ (الحالية) غيّرت طريقة الاستيراد. لو لقيت أمثلة قديمة على النت فيها `from moviepy.editor import ...` اكتبها بالشكل الجديد:
```python
from moviepy import VideoFileClip  # النسخة ٢
```

## إزاي تشيل السكتات من فيديو طويل (أسرع مكسب وقت)

```bash
pip install auto-editor
auto-editor long_video.mp4 --edit audio:-25dB --margin 0.2sec
```
بيطلع لك فيديو مقصوص بدون الصمت. بتحب تتحكم أكتر؟ شوف `auto-editor --help`.

## الترجمة: الترتيب الصح

1. **توليد** الترجمة من الصوت: `Workflows/03-auto-subtitles/` (بـ faster-whisper).
2. **مراجعة** النص العربي وتصحيح المصطلحات الطبية: Subtitle Edit (فيه تصحيح إملائي عربي).
3. **حرق** الترجمة على الفيديو: `Workflows/01-short-with-subtitles-and-logo/`.

## أوامر جاهزة كتير
[`ffmpeg-cheatsheet.md`](ffmpeg-cheatsheet.md) — المرجع اليومي: قص، مقاسات، صوت، دمج، سرعة، لوجو، ترجمة.
