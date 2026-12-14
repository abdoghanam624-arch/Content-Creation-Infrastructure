@echo off
REM ============================================================
REM  ٠١ - فيديو رأسي 9:16 + ترجمة عربية محروقة + لوجو
REM  الاستخدام:  run.bat clip.mp4 logo.png subs.srt
REM ============================================================
setlocal

set "CLIP=%~1"
if "%CLIP%"=="" set "CLIP=clip.mp4"
set "LOGO=%~2"
if "%LOGO%"=="" set "LOGO=logo.png"
set "SUBS=%~3"
if "%SUBS%"=="" set "SUBS=subs.srt"
set "OUT=%~4"
if "%OUT%"=="" set "OUT=output_short.mp4"
if "%FONT%"=="" set "FONT=Amiri"
if "%LOGO_WIDTH%"=="" set "LOGO_WIDTH=160"

if not exist "%CLIP%" goto :missing
if not exist "%LOGO%" goto :missing
if not exist "%SUBS%" goto :missing

echo بشتغل على: %CLIP%  (خط الترجمة: %FONT%)

ffmpeg -y -i "%CLIP%" -i "%LOGO%" -filter_complex "[0:v]scale=1080:1920:force_original_aspect_ratio=increase,crop=1080:1920,setsar=1[base];[1:v]scale=%LOGO_WIDTH%:-1[logo];[base][logo]overlay=W-w-40:60[v0];[v0]subtitles=%SUBS%:force_style='FontName=%FONT%,FontSize=20,PrimaryColour=&H00FFFFFF,OutlineColour=&H00000000,BorderStyle=1,Outline=2,Shadow=1,Alignment=2,MarginV=150'[v]" -map "[v]" -map 0:a? -c:v libx264 -preset medium -crf 20 -pix_fmt yuv420p -c:a aac -b:a 192k -movflags +faststart "%OUT%"

if errorlevel 1 goto :failed
echo خلص - الناتج: %OUT%
goto :end

:missing
echo خطأ: واحد من الملفات مش موجود (الفيديو / اللوجو / الترجمة)
goto :end

:failed
echo فشل الأمر. اقرأ آخر 5 سطور فوق لمعرفة السبب.

:end
endlocal
pause
