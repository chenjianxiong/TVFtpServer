# PowerShell Build Menu for TV FTP Server

function Show-Menu {
    Clear-Host
    Write-Host "===============================================" -ForegroundColor Cyan
    Write-Host "       TV FTP SERVER BUILD MENU               " -ForegroundColor Cyan
    Write-Host "===============================================" -ForegroundColor Cyan
    Write-Host " 1. Clean and Build (Standard)"
    Write-Host " 2. Clean Only"
    Write-Host " 3. Build Only (Skip Clean)"
    Write-Host " 4. Install APK to Device (via ADB)"
    Write-Host " 5. Exit"
    Write-Host "===============================================" -ForegroundColor Cyan
}

# Check if gradle-wrapper.jar exists
$wrapperJar = "gradle\wrapper\gradle-wrapper.jar"
if (-not (Test-Path $wrapperJar)) {
    Write-Host "Error: gradle-wrapper.jar not found. Please sync the project in Android Studio first." -ForegroundColor Red
    Pause
    exit 1
}

do {
    Show-Menu
    $input = Read-Host "Select an option [1-5]"
    
    switch ($input) {
        '1' {
            Write-Host "`nCleaning and Building..." -ForegroundColor Cyan
            & .\gradlew.bat clean assembleDebug
            if ($LASTEXITCODE -eq 0) {
                Write-Host "`nBuild Successful!" -ForegroundColor Green
                Write-Host "APK: app\build\outputs\apk\debug\tv-ftp-server.apk"
            } else {
                Write-Host "`nBuild Failed!" -ForegroundColor Red
            }
            Pause
        }
        '2' {
            Write-Host "`nCleaning project..." -ForegroundColor Cyan
            & .\gradlew.bat clean
            if ($LASTEXITCODE -eq 0) {
                Write-Host "Clean successful." -ForegroundColor Green
            } else {
                Write-Host "Clean failed." -ForegroundColor Red
            }
            Pause
        }
        '3' {
            Write-Host "`nBuilding (skipping clean)..." -ForegroundColor Cyan
            & .\gradlew.bat assembleDebug
            if ($LASTEXITCODE -eq 0) {
                Write-Host "`nBuild Successful!" -ForegroundColor Green
            } else {
                Write-Host "`nBuild Failed!" -ForegroundColor Red
            }
            Pause
        }
        '4' {
            if (Test-Path "app\build\outputs\apk\debug\tv-ftp-server.apk") {
                Write-Host "`nInstalling APK..." -ForegroundColor Cyan
                & adb install -r app\build\outputs\apk\debug\tv-ftp-server.apk
                if ($LASTEXITCODE -eq 0) {
                    Write-Host "Installation complete." -ForegroundColor Green
                } else {
                    Write-Host "Installation failed. Is the device connected?" -ForegroundColor Red
                }
            } else {
                Write-Host "`nError: APK not found. Please build the project first (Option 1 or 3)." -ForegroundColor Red
            }
            Pause
        }
        '5' {
            Write-Host "Exiting..."
            exit
        }
        Default {
            Write-Host "Invalid selection, please try again." -ForegroundColor Yellow
            Start-Sleep -Seconds 1
        }
    }
} while ($true)
