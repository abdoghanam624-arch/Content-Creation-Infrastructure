#!/usr/bin/env python3
# -*- coding: utf-8 -*-
'''
٠٣ — توليد ترجمة عربية (SRT) من صوت أو فيديو باستخدام faster-whisper.

أمثلة:
    python transcribe.py clip.mp4
    python transcribe.py clip.mp4 --model large-v3 --burn
    python transcribe.py voice.wav -o subs.srt

المتطلبات:
    pip install -r requirements.txt
    + FFmpeg متثبت (لو هتستخدم --burn)
'''

import argparse
import subprocess
import sys
from pathlib import Path

# إعدادات شكل الترجمة عند الحرق (تقدر تغيّر الخط والحجم من هنا)
BURN_STYLE = (
    "FontName=Amiri,FontSize=20,PrimaryColour=&H00FFFFFF,"
    "OutlineColour=&H00000000,BorderStyle=1,Outline=2,Shadow=1,"
    "Alignment=2,MarginV=150"
)


def to_srt_time(seconds: float) -> str:
    '''تحويل الثواني لصيغة التوقيت في SRT: 00:01:23,456'''
    total_ms = int(round(seconds * 1000))
    hours, rest = divmod(total_ms, 3_600_000)
    minutes, rest = divmod(rest, 60_000)
    secs, ms = divmod(rest, 1000)
    return f"{hours:02d}:{minutes:02d}:{secs:02d},{ms:03d}"


def main() -> int:
    parser = argparse.ArgumentParser(description="توليد ترجمة SRT عربية من ملف صوت أو فيديو")
    parser.add_argument("input", help="ملف الصوت أو الفيديو")
    parser.add_argument("-o", "--output", default=None, help="مسار ملف SRT الناتج")
    parser.add_argument("-m", "--model", default="medium",
                        help="حجم الموديل: tiny/base/small/medium/large-v3 (افتراضي: medium)")
    parser.add_argument("-l", "--language", default="ar", help="لغة الكلام (افتراضي: ar)")
    parser.add_argument("--device", default="cpu", help="cpu أو cuda")
    parser.add_argument("--compute-type", default="int8",
                        help="int8 للمعالج، float16 لكارت الشاشة")
    parser.add_argument("--burn", action="store_true",
                        help="حرق الترجمة على الفيديو بعد التوليد")
    args = parser.parse_args()

    src = Path(args.input)
    if not src.exists():
        print(f"خطأ: الملف مش موجود -> {src}")
        return 1

    try:
        from faster_whisper import WhisperModel
    except ImportError:
        print("مكتبة faster-whisper مش متثبتة. شغّل: pip install -r requirements.txt")
        return 1

    print(f">> بتحميل الموديل: {args.model} ({args.device}/{args.compute_type})")
    model = WhisperModel(args.model, device=args.device, compute_type=args.compute_type)

    print(">> بتفريغ الكلام... (أول مرة بتنزيل الموديل، استنى شوية)")
    segments, info = model.transcribe(
        str(src),
        language=args.language,
        vad_filter=True,      # يتجاهل أجزاء الصمت (توقيت أنضف)
        beam_size=5,
    )
    print(f">> اللغة المكتشفة: {info.language} (ثقة {info.language_probability:.0%})")

    out_path = Path(args.output) if args.output else src.with_suffix(".srt")
    blocks = []
    count = 0
    for i, seg in enumerate(segments, start=1):
        text = seg.text.strip()
        if not text:
            continue
        blocks.append(f"{i}\n{to_srt_time(seg.start)} --> {to_srt_time(seg.end)}\n{text}\n")
        count += 1
        print(f"   [{to_srt_time(seg.start)}] {text}")

    out_path.write_text("\n".join(blocks), encoding="utf-8")
    print(f"خلص ✔  {count} سطر ترجمة -> {out_path}")

    if args.burn:
        if src.suffix.lower() not in {".mp4", ".mov", ".mkv", ".webm", ".avi"}:
            print("تنبيه: --burn بيشتغل على ملفات الفيديو فقط.")
            return 0
        burned = src.with_name(f"{src.stem}_subbed.mp4")
        print(">> بحرق الترجمة على الفيديو...")
        cmd = [
            "ffmpeg", "-y", "-i", src.name,
            "-vf", f"subtitles={out_path.name}:force_style='{BURN_STYLE}'",
            "-c:v", "libx264", "-crf", "20", "-pix_fmt", "yuv420p",
            "-c:a", "copy", burned.name,
        ]
        # بنشغّل الأمر من نفس فولدر الملفات عشان اسم الترجمة يبقى بسيط
        result = subprocess.run(cmd, cwd=str(src.parent))
        if result.returncode != 0:
            print("فشل حرق الترجمة. تأكد إن FFmpeg متثبت ومبني مع libass.")
            return result.returncode
        print(f"خلص ✔  {burned}")

    return 0


if __name__ == "__main__":
    sys.exit(main())
