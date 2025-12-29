@echo off
echo Building TV FTP Server...

REM Run Gradle build
call gradlew.bat clean assembleDebug

if %ERRORLEVEL% EQU 0 (
    echo --------------------------------------------------
    echo Build Successful!
    echo APK Location: app\build\outputs\apk\debug\tv-ftp-server.apk
    echo --------------------------------------------------
    
    set /p choice="Do you want to install the APK to a connected device? (y/n): "
    if /i "%choice%"=="y" (
        echo Installing APK...
        adb install -r app\build\outputs\apk\debug\tv-ftp-server.apk
        if %ERRORLEVEL% EQU 0 (
            echo Installation complete.
        ) else (
            echo Installation failed. Please check if your device is connected via ADB.
        )
    )
) else (
    echo --------------------------------------------------
    echo Build Failed!
    echo --------------------------------------------------
    exit /b %ERRORLEVEL%
)
pause
