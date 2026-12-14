# تنضيف الصوت: من تسجيل دوشة لصوت نضيف

## ١. أسرع طريقة: FFmpeg (مفيش تنزيل زيادة)

```bash
ffmpeg -i raw.wav -af "highpass=f=85,lowpass=f=12000,afftdn=nf=-25,loudnorm=I=-16:TP=-1.5:LRA=11" -ar 48000 clean.wav
```

اللي بيحصل بالترتيب:
- `highpass=f=85` — يشيل الهدير الواطي (تكييف، مروحة، زنة).
- `lowpass=f=12000` — يشيل الصفير العالي.
- `afftdn=nf=-25` — يشيل ضوضاء الخلفية الثابتة.
- `loudnorm=I=-16:TP=-1.5:LRA=11` — يظبط علو الصوت لمستوى مناسب للمنصات.

## ٢. أحسن جودة: DeepFilterNet

```bash
pip install deepfilternet
deep-filter raw.wav -o cleaned
# بعدين ظبط العلو:
ffmpeg -i cleaned/raw.wav -af "loudnorm=I=-16:TP=-1.5:LRA=11" -ar 48000 clean.wav
```

`deep-filter` بيشتغل على ملفات WAV. حوّل أي حاجة قبلها:
```bash
ffmpeg -i input.mp4 -vn -ar 48000 -ac 1 raw.wav
```

## ٣. لو فيه موسيقى في الخلفية وعايز تشيلها

```bash
pip install demucs
demucs --two-stems=vocals input.wav
# الناتج في separated/*/vocals.wav
```

## ٤. أرقام مهمة للعلو

| المنصة | الهدف التقريبي |
| --- | --- |
| يوتيوب | ‎-14 LUFS |
| تيك توك / ريلز | ‎-14 إلى ‎-16 LUFS |
| بودكاست (كلام) | ‎-16 LUFS |

`-16` رقم آمن لكل حاجة. لو الصوت عالي بزيادة المنصة هتخفضه، ولو واطي هيرفع الضوضاء معاه.

## ٥. ترتيب الشغل الصح

1. سجّل في أهدى مكان متاح.
2. حوّل لـ WAV أحادي (mono) 48kHz.
3. شيل الضوضاء.
4. ظبط العلو (loudnorm).
5. صدّر MP3 192kbps أو AAC للمونتاج.

**قاعدة:** التنضيف مش بيعمل معجزات. لو التسجيل الأصلي وحش، أعِد التسجيل — أسرع من أي أداة.

## ٦. فحص سريع للجودة

```bash
ffmpeg -i clean.wav -af "volumedetect" -f null -
```
شوف `mean_volume` — لو أقل من ‎-25dB يبقى الصوت واطي، ولو قريب من 0dB يبقى فيه clipping (تشويه).
