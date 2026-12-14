@echo off
REM ============================================================
REM  02 - تعليق صوتي من نص + تنضيف وظبط علو الصوت
REM  الاستخدام:  run.bat script.txt
REM ============================================================
setlocal

set "TEXT_FILE=%~1"
if "%TEXT_FILE%"=="" set "TEXT_FILE=script.txt"
set "VOICE=%~2"
if "%VOICE%"=="" set "VOICE=ar_JO-kareem-medium"
set "RAW=narration_raw.wav"
set "OUT=%~3"
if "%OUT%"=="" set "OUT=narration_clean.mp3"

if not exist "%TEXT_FILE%" goto :missing

echo ^>^> بتأكد من وجود الصوت: %VOICE%
python -m piper_tts.download_voices %VOICE%

echo ^>^> بتوليد الكلام...
python -m piper_tts -m %VOICE% --input-file "%TEXT_FILE%" -d wavs
if errorlevel 1 goto :failed

REM دمج ملفات WAV اللي اتولدت (واحد لكل سطر) في ملف واحد
echo file 'wavs/1.wav' > list.txt
for %%f in (wavs\*.wav) do echo file '%%f' >> list.txt
ffmpeg -y -f concat -safe 0 -i list.txt -c copy "%RAW%"
if errorlevel 1 goto :failed

echo ^>^> بتنضيف الصوت...
ffmpeg -y -i "%RAW%" -af "highpass=f=85,lowpass=f=12000,afftdn=nf=-25,loudnorm=I=-16:TP=-1.5:LRA=11" -ar 48000 -b:a 192k "%OUT%"
if errorlevel 1 goto :failed

echo خلص - الناتج: %OUT%
goto :end

:missing
echo خطأ: ملف النص مش موجود - %TEXT_FILE%
goto :end

:failed
echo فشل أمر. اقرأ آخر 5 سطور فوق.

:end
endlocal
pause
