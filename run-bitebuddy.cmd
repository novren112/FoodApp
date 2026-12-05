@echo off
setlocal
set "SDK=%LOCALAPPDATA%\Android\Sdk"
set "AVD=BiteBuddy_Pixel_8_API_36"

if not exist "%SDK%\emulator\emulator.exe" (
  echo Android emulator was not found at:
  echo   %SDK%\emulator\emulator.exe
  echo.
  echo Install Android Studio or the Android SDK emulator first.
  pause
  exit /b 1
)

echo Starting BiteBuddy on the Android emulator...
echo AVD: %AVD%
echo.
echo Once Android boots, open BiteBuddy from the app drawer.
echo If the AVD is already running, close that emulator first.
start "BiteBuddy emulator" "%SDK%\emulator\emulator.exe" -avd "%AVD%" -gpu swiftshader_indirect
endlocal
