# تعليق صوتي عربي مجاني (خطوة بخطوة)

## الخيار ١ — Piper: الأسرع والأسهل (ابدأ من هنا)

**بيدعم عربي فعلاً** (أصوات أردنية: `kareem` و`clartts`). صوته واضح ومفهوم، مش زي الأصوات التجارية، بس بينجز الشغل.

```bash
# ١. ثبّت (مرة واحدة)
pip install piper-tts

# ٢. شوف قائمة الأصوات المتاحة
python3 -m piper_tts.download_voices

# ٣. نزّل صوت عربي
python3 -m piper_tts.download_voices ar_JO-kareem-medium

# ٤. حوّل نص لكلام
python3 -m piper_tts -m ar_JO-kareem-medium -f narration.wav -- "أهلاً بيك، النهاردة هنتكلم عن الكلى في ٣ نقط."
```

على ويندوز، استبدل `python3` بـ `python`.

خيارات مفيدة:
```bash
--sentence-silence 0.25   # وقفة ربع ثانية بين الجمل (مريح للأذن)
--volume 0.9              # مستوى الصوت
--cuda                    # لو عندك كارت شاشة نفيديا
```

### من ملف نصي كامل
```bash
TEXT="$(tr '\n' ' ' < script.txt)"
python3 -m piper_tts -m ar_JO-kareem-medium -f narration.wav --sentence-silence 0.25 -- "$TEXT"
```
جاهز كسكربت: [`Workflows/02-tts-and-audio-cleanup/`](../Workflows/02-tts-and-audio-cleanup/README.md)

---

## الخيار ٢ — Chatterbox: صوت طبيعي + استنساخ صوتك

**الترخيص MIT، بيدعم العربية** (٢٣ لغة). محتاج جهاز قوي، وGPU يخليه أسرع بكتير. بيحط علامة مائية غير مسموعة في الصوت (للأمان) — مش مشكلة للاستخدام العادي.

```bash
pip install chatterbox-tts
```

```python
import torchaudio as ta
from chatterbox.mtl_tts import ChatterboxMultilingualTTS

model = ChatterboxMultilingualTTS.from_pretrained(device="cpu", t3_model="v3")

text = "الكلى بتفلتر حوالي ١٨٠ لتر دم في اليوم، وبتطلع بول أقل من ٢ لتر."
wav = model.generate(text, language_id="ar")
ta.save("narration.wav", wav, model.sr)
```

عايز صوت معيّن (صوتك مثلاً)؟ ادي له عينة:
```python
wav = model.generate(text, language_id="ar", audio_prompt_path="my_voice.wav")
```
العينة تكون ٦-١٥ ثانية، نضيفة، بدون موسيقى.

---

## الخيار ٣ — Habibi-TTS: عربي بلهجة (مصري/خليجي/شامي)

مستودع بحثي جديد (MIT) متخصص في اللهجات العربية. بيشتغل بنفس فكرة F5-TTS: تدي له عينة صوت + نص العينة + النص المطلوب.

```bash
pip install habibi-tts
```

```bash
habibi-tts_infer-cli \
  --ref_audio "sample.wav" \
  --ref_text "النص اللي متقال في العينة" \
  --gen_text "النص اللي عايزه يتقال"
```

فيه واجهة رسومية: `habibi-tts_infer-gradio`

**ملاحظة:** لسه جديد، فممكن تلاقي مشاكل في التثبيت. لو حصل، ارجع لـ Piper وخلّص شغلك.

---

## الخيار ٤ — eSpeak NG: احتياطي على أي جهاز

```bash
# ويندوز: نزّل المثبت من صفحة الإصدارات على GitHub
# لينكس:
sudo apt install espeak-ng
espeak-ng -v ar -s 150 -w out.wav "نص عربي هنا"
```
صوته روبوتي بوضوح. استخدمه للاختبار السريع أو لو كل حاجة تانية فشلت.

---

## أي واحد أختار؟

| حالتك | استخدم |
| --- | --- |
| عايز أخلص فيديو النهاردة | **Piper** |
| عندي GPU وعايز صوت قريب من البشري | Chatterbox |
| عايز لهجة مصرية محددة | Habibi-TTS بعينة صوت مصرية |
| جهاز ضعيف/مفيش إنترنت | eSpeak NG |

## نصائح بتفرق في جودة النطق

1. **جملة واحدة في السطر**، ونقطة في آخرها. النطق الآلي بيتلخبط في الجمل الطويلة.
2. **الأرقام بالحروف**: "١٨٠ لتر" ← "مية وتمانيين لتر".
3. **فك الاختصارات**: "ض.د" ← "ضغط الدم".
4. **الكلمات الإنجليزية**: لو ليها بديل عربي استخدمه، الصوت العربي بينطق الإنجليزي بلكنة غريبة.
5. **اسمع ١٠ ثواني الأول** قبل ما تعمل الفيديو كله.
6. **بعد التوليد، نضّف الصوت** (شوف `cleanup-audio.md`) وظبط العلو على ‎-16 LUFS.

## أخلاق وقانون
استنساخ صوت حد تاني من غير إذنه ممنوع قانوناً وأخلاقاً. صوتك إنت، أو صوت متبرع بموافقته.
