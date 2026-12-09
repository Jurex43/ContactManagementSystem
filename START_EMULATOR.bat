@echo off
setlocal EnableExtensions

set "AVD=Contact_Phone_API_37_2"
set "SDK=%LOCALAPPDATA%\Android\Sdk"
set "ADB=%SDK%\platform-tools\adb.exe"
set "EMULATOR=%SDK%\emulator\emulator.exe"
set "SERIAL=emulator-5554"
set "APK=%~dp0app\build\outputs\apk\debug\app-debug.apk"
set "AVD_DIR=%USERPROFILE%\.android\avd\Contact_Phone_API_37_2.avd"
set "AVD_INI=%USERPROFILE%\.android\avd\Contact_Phone_API_37_2.ini"

if not exist "%SDK%\platform-tools\adb.exe" (
    echo Android SDK not found at "%SDK%".
    pause
    exit /b 1
)

if not exist "%AVD_INI%" (
    echo Re-creating missing emulator definition...
    >"%AVD_INI%" echo avd.ini.encoding=UTF-8
    >>"%AVD_INI%" echo path=%AVD_DIR%
    >>"%AVD_INI%" echo path.rel=avd\Contact_Phone_API_37_2.avd
    >>"%AVD_INI%" echo target=android-37.2
)

tasklist /FI "IMAGENAME eq qemu-system-x86_64.exe" 2>nul | find /I "qemu-system-x86_64.exe" >nul
if errorlevel 1 (
    echo Starting the Contact Phone API 37.2 emulator...
    start "Android Emulator" "%EMULATOR%" -avd %AVD% -port 5554 -no-snapshot -no-audio
) else (
    echo An emulator is already running. Connecting to it...
)

echo Waiting for the emulator to start. The first boot can take a few minutes...
"%ADB%" -s %SERIAL% wait-for-device

:wait_boot
set "BOOT="
for /f "delims=" %%B in ('"%ADB%" -s %SERIAL% shell getprop sys.boot_completed 2^>nul') do set "BOOT=%%B"
if not "%BOOT%"=="1" (
    timeout /t 3 /nobreak >nul
    goto wait_boot
)

echo Installing the Contact Management System...
"%ADB%" -s %SERIAL% install -r "%APK%"
echo Opening the app...
"%ADB%" -s %SERIAL% shell am start -n com.example.contactmanagementsystem/.MainActivity

echo.
echo The app is now running on the PC emulator.
pause
