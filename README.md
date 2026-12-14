# البنية التحتية لصناعة المحتوى 🎬

مستودع فيه **أدوات مجانية ومفتوحة المصدر** تعمل على جهازك، تغطي رحلة الفيديو القصير كاملة: من الفكرة، للسكربت، للصوت، للصورة، للفيديو النهائي بالترجمة.

> **كل أداة هنا مجانية 100%، بدون اشتراك وبدون حساب وبدون سيرفر مدفوع.**
> كل أداة تم التحقق منها على GitHub (وجود المستودع + الترخيص + عدد النجوم + آخر نشاط) في **ديسمبر 2026**. أرقام النجوم تقريبية وبتتغير.

---

## إيه اللي هتكسبه من المستودع ده؟

1. **قوائم أدوات متحقق منها** — اسم الأداة، لينك GitHub، الترخيص، النجوم، آخر نشاط، ووظيفتها في سطر واحد.
2. **وصفات جاهزة (Workflows)** — أوامر كاملة تنسخها وتشغّلها زي ما هي، معلّق عليها بالعربي.
3. **شرح مبسّط** — كل مصطلح تقني جنبه تفسير في سطر.

---

## ابدأ من هنا (٥ خطوات)

1. **ثبّت الأساسيات** (FFmpeg + Python + Git) — الأوامر تحت في قسم [تثبيت الأساسيات](#تثبيت-الأساسيات).
2. **جهّز الفكرة والسكربت** من فولدر [`Scripts/`](Scripts/README.md).
3. **اعمل التعليق الصوتي** (فويس أوفر) من فولدر [`Audio/`](Audio/README.md).
4. **اعمل الصور والثمبنيل** من فولدر [`Visuals/`](Visuals/README.md).
5. **جمّع الفيديو** من فولدر [`Video_Automation/`](Video_Automation/README.md)، وأسهل بداية عملية: [`Workflows/01-short-with-subtitles-and-logo`](Workflows/01-short-with-subtitles-and-logo/README.md).

---

## خريطة سريعة: عايز تعمل إيه ← تستخدم إيه

| اللي عايزه | الأداة | الفولدر |
| --- | --- | --- |
| أفكار ومواضيع لفيديوهات | Ollama + قوالب برومبت عربية | `Scripts/` |
| سكربت فيديو منظم | قالب سكربت + Fabric | `Scripts/` |
| أسأل كتب/ملاحظات/PDF | AnythingLLM | `Scripts/` |
| صوت تعليق عربي | Piper (سريع) / Chatterbox / Habibi-TTS (أطبيعي) | `Audio/` |
| أنضّف الصوت من الضوضاء | DeepFilterNet / FFmpeg | `Audio/` |
| أحوّل كلام لنص | faster-whisper / whisper.cpp | `Audio/` |
| صور وثمبنيل بالذكاء الاصطناعي | ComfyUI / Stable Diffusion WebUI | `Visuals/` |
| أشيل خلفية صورة | rembg | `Visuals/` |
| أرفع جودة صورة صغيرة | Upscayl | `Visuals/` |
| رسومات متحركة للشرح | Manim | `Visuals/` |
| قص فيديو بسرعة بدون فقدان جودة | LosslessCut / auto-editor | `Video_Automation/` |
| تجميع وتحرير الفيديو بأوامر | FFmpeg / MoviePy | `Video_Automation/` |
| ترجمة مكتوبة (SRT) وحرقها على الفيديو | faster-whisper + Subtitle Edit + FFmpeg | `Video_Automation/` |

---

## تثبيت الأساسيات

### ويندوز (PowerShell)
```powershell
winget install Gyan.FFmpeg
winget install Python.Python.3.12
winget install Git.Git
```
> مهم: نسخة FFmpeg من Gyan بتتضمن `libass` اللي بتحرق الترجمة العربية صح. لو حمّلت FFmpeg من مكان تاني وتلاقي خطأ في فلتر `subtitles`، غيّرها لنسخة Gyan.

### ماك
```bash
brew install ffmpeg python git
```

### لينكس (أوبونتو / دبيان)
```bash
sudo apt update && sudo apt install -y ffmpeg python3 python3-pip git fonts-noto-naskh-arabic
```

### خط عربي للترجمة (مهم)
FFmpeg بيرسم الترجمة بخط من الجهاز. لو الخط مش متثبت، العربي بيطلع مربعات. ثبّت خط عربي زي **Amiri** أو **Noto Naskh Arabic**، وتأكد إنه موجود:
```bash
fc-list | grep -i -E "amiri|naskh"
```

---

## مصطلحات بسيطة (كل مصطلح في سطر)

| المصطلح | معناه ببساطة |
| --- | --- |
| **الطرفية / Terminal** | الشاشة السوداء اللي بتكتب فيها أوامر بدل ما تدوس بأيدك. |
| **CLI** | برنامج بيتشغل بأوامر مكتوبة في الطرفية بدل واجهة وزراير. |
| **FFmpeg** | المقص والسكينة بتاع الفيديو والصوت: قص، دمج، ترجمة، تحويل صيغ. |
| **TTS** | تحويل نص لكلام مسموع (Text-to-Speech). |
| **STT / Whisper** | تحويل كلام مسموع لنص مكتوب (Speech-to-Text). |
| **SRT** | ملف ترجمة بسيط: توقيت + الكلام، بيفتحه أي برنامج فيديو. |
| **موديل** | ملف كبير "اتدرّب" على حاجة معينة (كلام، صور، ترجمة) وبيشتغل محلياً على جهازك. |
| **pip** | برنامج تنزيل مكتبات بايثون: `pip install اسم_المكتبة`. |
| **GPU / كارت شاشة** | بيخلي الموديلات التقيلة أسرع بكتير. من غيره بتشتغل على المعالج وأبطأ. |
| **libass** | المكتبة اللي FFmpeg بيرسم بيها الترجمة على الفيديو. |
| **LUFS** | وحدة قياس علو الصوت اللي المنصات بتعايره؛ المهم إن صوتك مايكونش عالي أو واطي عن اللازم. |

---

## ملاحظات صريحة قبل ما تبدأ

- **الأدوات المجانية مش سحر.** الموديلات المحلية (صور/صوت) أقل جودة من الخدمات المدفوعة، ومحتاجة جهاز قوي. ابدأ بالخفيف: `Piper` للصوت و`faster-whisper` بموديل `medium` للترجمة.
- **الترتيب الأسرع للنتيجة:** سكربت ← صوت من Piper ← ترجمة من faster-whisper ← تجميع وحرق الترجمة بـ FFmpeg. كل ده يشتغل على لابتوب عادي.
- **اللي محتاج GPU:** ComfyUI / Stable Diffusion WebUI / Chatterbox / Habibi-TTS. مش مستحيل على المعالج، بس بطيء جداً.
- **كل أداة ليها ترخيصها الخاص** (اقرأ قسم الترخيص تحت). المستودع ده محتوى تعليمي وأوامر جاهزة، والأدوات نفسها ملك أصحابها.

---

## الترخيص — ببساطة

- **MIT / Apache-2.0 / BSD / Unlicense**: استخدم وعدّل ووزّع براحتك، حتى تجارياً، بشرط تحتفظ بإشعار الترخيص.
- **GPL / AGPL**: استخدم وعدّل براحتك، **لكن** لو وزّعت نسخة معدّلة من البرنامج نفسه لازم تنشر الكود المصدري بتاعك تحت نفس الترخيص. استخدامك الشخصي في فيديوهاتك مفيش عليه أي قيد.
- **موديلات الذكاء الاصطناعي ليها ترخيص منفصل عن الكود.** بعض الموديلات (زي SDXL أو موديلات صوت معينة) ليها شروط استخدام. راجع صفحة الموديل على Hugging Face قبل الاستخدام التجاري.
- **الأدوات اللي بتعمل فيديو من صوت/صورة شخص حقيقي**: لازم موافقة الشخص. القانون والأخلاق قبل أي حاجة.

> ملف LICENSE للمستودع نفسه **مش مضاف** لحد ما تقرر إنت. لو عايز تخليه مفتوح للعالم، أضف ملف `LICENSE` بترخيص MIT أو CC BY 4.0 للمحتوى.

---

## الأمان
مفيش أي مفتاح API أو توكن في المستودع ده. قبل ما تعمل commit لأي حاجة، اقرأ [`SECURITY.md`](SECURITY.md).

---

## تطبيقات الأندرويد 📱

كل أداة ليها تطبيق أندرويد لوحده، وكمان تطبيق واحد (hub) فيه كل الأدوات وبتحط فيه أي لينك جديد.
كل التطبيقات بتتثبت جنب بعض، وبتتحدّث من نفس اللينك في كل مرة.

| التطبيق | الملف | التحميل |
| --- | --- | --- |
| أدوات عبده (التطبيق الكامل) | `hub.apk` | [تحميل](https://github.com/abdoghanam624-arch/Content-Creation-Infrastructure/releases/download/apk-latest/hub.apk) |
| لوحة المرشحين | `candidates.apk` | [تحميل](https://github.com/abdoghanam624-arch/Content-Creation-Infrastructure/releases/download/apk-latest/candidates.apk) |
| صفحة الرسايل | `messages.apk` | [تحميل](https://github.com/abdoghanam624-arch/Content-Creation-Infrastructure/releases/download/apk-latest/messages.apk) |
| جدول النهارده | `schedule.apk` | [تحميل](https://github.com/abdoghanam624-arch/Content-Creation-Infrastructure/releases/download/apk-latest/schedule.apk) |
| الداشبورد | `dashboard.apk` | [تحميل](https://github.com/abdoghanam624-arch/Content-Creation-Infrastructure/releases/download/apk-latest/dashboard.apk) |
| المهام | `tasks.apk` | [تحميل](https://github.com/abdoghanam624-arch/Content-Creation-Infrastructure/releases/download/apk-latest/tasks.apk) |
| المصروفات | `expenses.apk` | [تحميل](https://github.com/abdoghanam624-arch/Content-Creation-Infrastructure/releases/download/apk-latest/expenses.apk) |
| العملاء | `clients.apk` | [تحميل](https://github.com/abdoghanam624-arch/Content-Creation-Infrastructure/releases/download/apk-latest/clients.apk) |
| الفواتير والمخزون | `invoices.apk` | [تحميل](https://github.com/abdoghanam624-arch/Content-Creation-Infrastructure/releases/download/apk-latest/invoices.apk) |
| محرر الصور | `image-editor.apk` | [تحميل](https://github.com/abdoghanam624-arch/Content-Creation-Infrastructure/releases/download/apk-latest/image-editor.apk) |
| QR | `qr.apk` | [تحميل](https://github.com/abdoghanam624-arch/Content-Creation-Infrastructure/releases/download/apk-latest/qr.apk) |
| السيرة الذاتية | `cv.apk` | [تحميل](https://github.com/abdoghanam624-arch/Content-Creation-Infrastructure/releases/download/apk-latest/cv.apk) |
| أدوات PDF | `pdf.apk` | [تحميل](https://github.com/abdoghanam624-arch/Content-Creation-Infrastructure/releases/download/apk-latest/pdf.apk) |

> أسماء الملفات بالإنجليزي لأن جيت‌هاب بيشيل الحروف العربية من أسماء الملفات، لكن اسم كل تطبيق على الموبايل بالعربي.
> رابط التطبيق الكامل: `https://github.com/abdoghanam624-arch/Content-Creation-Infrastructure/releases/download/apk-latest/app-debug.apk`
