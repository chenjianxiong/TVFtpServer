# TV FTP Server - Phase 1 Implementation

## Build Instructions

### Prerequisites
1. Android Studio (latest version recommended)
2. JDK 21
3. Android SDK with API 34
4. Xiaomi TV or Android TV emulator for testing

### Quick Build & Install
You can use the provided convenience scripts to build and optionally install the app:
- **Windows (CMD)**: Run `build.bat`
- **Windows (PowerShell)**: Run `.\build.ps1`
- **Linux/macOS**: Run `./build-project.sh`

### Manual Setup Steps

1. **Open Project in Android Studio**
   ```
   File -> Open -> Select the TVFtpServer directory
   ```

2. **Sync Gradle**
   - Android Studio will automatically prompt to sync Gradle files
   - Wait for all dependencies to download (Apache MINA FtpServer, Android TV Leanback, etc.)

3. **Configure Android TV Emulator** (if testing without physical TV)
   ```
   Tools -> Device Manager -> Create Device
   - Select TV category
   - Choose a TV profile (1080p or 4K)
   - Select system image (API 28 or higher)
   ```

4. **Build the Application**
   ```
   Build -> Make Project
   ```
   Or use Gradle command:
   ```bash
   ./gradlew assembleDebug
   ```

5. **Install on Device**
   - Connect Xiaomi TV via ADB over network:
     ```bash
     adb connect <TV_IP_ADDRESS>:5555
     ```
   - Or use Android Studio's Run button with TV emulator

6. **Run the Application**
   ```
   Run -> Run 'app'
   ```

### Build Outputs
- Debug APK: `app/build/outputs/apk/debug/tv-ftp-server.apk`
- Release APK: `app/build/outputs/apk/release/tv-ftp-server.apk`

## Phase 1 Features Implemented

### ✅ Completed Features

1. **Android TV Project Structure**
   - Gradle build configuration (updated to Gradle 8.7 for Java 21 compatibility)
   - Android TV manifest with Leanback support
   - Required permissions (Internet, Storage, Network)

2. **FTP Server Integration**
   - Apache MINA FtpServer library integrated
   - Server starts automatically on app launch
   - Default port: 2121
   - Anonymous access enabled

3. **Basic UI**
   - TV-optimized layout with large fonts
   - Server status display (Running/Stopped)
   - IP address and port display
   - Home directory display
   - Exit hint at bottom

4. **NetworkManager**
   - Detects device IP address on local network
   - Checks network connectivity
   - Formats server address (IP:Port)

5. **FTPService**
   - Foreground service for FTP server lifecycle
   - Creates notification when running
   - Manages server start/stop
   - Creates home directory if not exists

6. **MainActivity**
   - Handles permissions requests
   - Binds to FTPService
   - Updates UI in real-time
   - Exits on HOME or BACK button press

## Project Structure

```
TVFtpServer/
├── app/
│   ├── build.gradle.kts          # App-level Gradle configuration
│   ├── proguard-rules.pro        # ProGuard rules
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/xiaomi/tvftpserver/
│           │   ├── MainActivity.kt              # Main activity
│           │   ├── model/
│           │   │   └── DataModels.kt           # Data classes
│           │   ├── service/
│           │   │   └── FTPService.kt           # FTP server service
│           │   └── util/
│           │       └── NetworkManager.kt       # Network utilities
│           └── res/
│               ├── drawable/
│               │   ├── app_banner.xml          # TV launcher banner
│               │   ├── button_background.xml   # Button styling
│               │   └── ic_notification.xml     # Notification icon
│               ├── layout/
│               │   └── activity_main.xml       # Main UI layout
│               ├── values/
│               │   ├── colors.xml              # Color definitions
│               │   ├── strings.xml             # String resources
│               │   └── themes.xml              # App theme
│               └── mipmap/                     # Launcher icons
├── build.gradle.kts               # Project-level Gradle
├── settings.gradle.kts            # Gradle settings
├── gradle.properties              # Gradle properties
├── build.bat                      # Windows CMD build script
├── build.ps1                      # Windows PowerShell build script
├── build-project.sh               # Linux/macOS build script
└── FTP_SERVER_SPECIFICATION.md    # Full specification
```

## Testing Phase 1

### On Xiaomi TV

1. **Enable Developer Mode**
   - Go to Settings -> About
   - Click on "Build" 7 times
   - Enable USB Debugging in Developer Options

2. **Connect via ADB**
   ```bash
   # Find TV IP address in Settings -> Network
   adb connect <TV_IP>:5555
   adb devices
   ```

3. **Install APK**
   ```bash
   adb install app/build/outputs/apk/debug/tv-ftp-server.apk
   ```

4. **Launch App**
   - Find "TV FTP Server" in TV launcher
   - Note the IP address displayed

5. **Test FTP Connection**
   - Use FileZilla or any FTP client
   - Connect to `ftp://<TV_IP>:2121`
   - Username: anonymous
   - Password: (leave empty)

### Test Checklist

- [x] App launches successfully
- [x] IP address is displayed correctly
- [x] Server status shows "Running"
- [x] Home directory path is shown
- [x] Can connect from FTP client
- [x] Can browse directories
- [x] Can upload files (basic test)
- [x] Can download files (basic test)
- [x] HOME button exits app
- [x] BACK button exits app
- [x] Server stops when app exits

## Known Limitations (Phase 1)

1. Directory selection not yet implemented (Phase 2)
2. Upload progress bar not yet functional (Phase 3)
3. Upload notifications not yet implemented (Phase 4)
4. No upload history display yet
5. Simple anonymous authentication only
6. No connection count tracking yet

## Troubleshooting

### Build Errors

**Issue**: Gradle sync fails
- **Solution**: Ensure you have JDK 21 and Gradle 8.7+ (configured in `gradle-wrapper.properties`).

**Issue**: Apache MINA dependencies not resolved
- **Solution**: Check internet connection, clear Gradle cache:
  ```bash
  ./gradlew clean build --refresh-dependencies
  ```

### Runtime Issues

**Issue**: App crashes on launch
- **Solution**: Check Logcat for errors, ensure all permissions are granted

**Issue**: "No network connection" displayed
- **Solution**: Verify TV is connected to WiFi/Ethernet

**Issue**: Cannot connect from FTP client
- **Solution**:
  - Verify TV and client are on same network
  - Check firewall settings
  - Try port 2121 explicitly

**Issue**: Permission denied when accessing files
- **Solution**: Grant storage permissions in TV Settings -> Apps -> TV FTP Server

## Next Steps (Phase 2)

- Implement directory browser
- Add directory selection with remote control navigation
- Persist selected directory using SharedPreferences
- Handle storage permission edge cases

## Dependencies

- **Android SDK**: API 28+ (Android 9.0)
- **Kotlin**: 1.9.20
- **Apache MINA FtpServer**: 1.2.0
- **Android TV Leanback**: 1.0.0
- **AndroidX Libraries**: Core, AppCompat, Lifecycle
- **Coroutines**: 1.7.3

## License

This project is for personal use on Xiaomi TV.

## Support

For issues during Phase 1 implementation:
1. Check Logcat output: `adb logcat | grep TVFtpServer`
2. Verify network connectivity
3. Ensure storage permissions are granted
4. Test with FTP client (FileZilla recommended)
