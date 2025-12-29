# Xiaomi TV FTP Server - Application Specification

## Document Information
- **Version**: 1.0
- **Date**: December 29, 2025
- **Project**: TV FTP Server for Xiaomi TV
- **Target Platform**: MiTV OS 2.9.6

---

## 1. Project Overview

### 1.1 Purpose
Develop an FTP server application that runs natively on Xiaomi TV, allowing users to transfer files to/from the TV over the local network.

### 1.2 Target Device Specifications
- **Processor**: Cortex A55 4 cores
- **Operating System**: MiTV OS 2.9.6
- **Architecture**: ARM64

### 1.3 Goals
- Provide simple file transfer capability to Xiaomi TV
- User-friendly interface optimized for TV remote control
- Real-time feedback on file transfer operations
- Minimal resource consumption

---

## 2. Functional Requirements

### 2.1 Core Features

#### 2.1.1 FTP Server Management
- **FR-001**: The application shall start an FTP server instance on application launch
- **FR-002**: The server shall bind to an available port (default: 2121, configurable)
- **FR-003**: The server shall support standard FTP protocol (RFC 959)
- **FR-004**: The server shall accept connections from FTP clients on the local network
- **FR-005**: The server shall stop gracefully when the application exits

#### 2.1.2 Network Information Display
- **FR-006**: The UI shall display the TV's IP address
- **FR-007**: The UI shall display the FTP server port number
- **FR-008**: The information shall be prominently displayed and easy to read from a distance
- **FR-009**: The UI shall display connection status (Running/Stopped)

#### 2.1.3 Home Directory Selection
- **FR-010**: The UI shall provide a file browser interface to select FTP home directory
- **FR-011**: The default home directory shall be the TV's external storage or `/sdcard/`
- **FR-012**: The application shall validate write permissions for selected directory
- **FR-013**: The selected path shall be displayed on the main UI
- **FR-014**: The home directory selection shall be navigable using TV remote control
- **FR-015**: The application shall persist the selected directory across sessions

#### 2.1.4 File Upload Monitoring
- **FR-016**: The application shall detect when a file upload begins
- **FR-017**: The UI shall display a progress bar showing upload completion percentage
- **FR-018**: The progress bar shall update in real-time during upload
- **FR-019**: The UI shall display the current file name being uploaded
- **FR-020**: The UI shall display transfer speed (KB/s or MB/s)

#### 2.1.5 Upload Completion Notification
- **FR-021**: Upon upload completion, the application shall display:
  - Uploaded file name
  - Complete file path on TV
  - File size (in human-readable format: KB/MB/GB)
  - Upload timestamp
- **FR-022**: The notification shall remain visible for at least 5 seconds
- **FR-023**: Multiple upload notifications shall be queued/stacked

#### 2.1.6 Application Exit
- **FR-024**: The application shall exit when the HOME button is pressed
- **FR-025**: The application shall exit when the RETURN/BACK button is pressed
- **FR-026**: Before exiting, the application shall:
  - Stop the FTP server
  - Close all active connections
  - Release all resources
  - Save current configuration

---

## 3. Non-Functional Requirements

### 3.1 Performance
- **NFR-001**: FTP server shall start within 2 seconds
- **NFR-002**: UI shall respond to remote control input within 200ms
- **NFR-003**: Progress bar shall update at least every 500ms
- **NFR-004**: Application shall consume less than 50MB of RAM during idle
- **NFR-005**: Server shall support multiple concurrent connections (minimum 3)

### 3.2 Usability
- **NFR-006**: All UI elements shall be readable from 10 feet distance
- **NFR-007**: UI shall use large fonts suitable for TV display
- **NFR-008**: Navigation shall be intuitive using only directional and select buttons
- **NFR-009**: Color contrast shall meet TV viewing standards

### 3.3 Reliability
- **NFR-010**: Application shall handle network disconnections gracefully
- **NFR-011**: Application shall recover from failed uploads without crashing
- **NFR-012**: Application shall log errors for debugging purposes

### 3.4 Security
- **NFR-013**: FTP server shall support optional authentication (username/password)
- **NFR-014**: Default configuration shall warn users about network security
- **NFR-015**: Application shall restrict access to local network only (no WAN)

---

## 4. User Interface Design

### 4.1 Main Screen Layout

```
╔════════════════════════════════════════════════════════════╗
║                  TV FTP Server                             ║
║                                                            ║
║  Status: ● Running                                        ║
║                                                            ║
║  Server Address: 192.168.1.100:2121                       ║
║                                                            ║
║  Home Directory:                                          ║
║  /storage/emulated/0/FTPServer/                          ║
║  [Change Directory]                                       ║
║                                                            ║
║  ┌──────────────────────────────────────────────┐        ║
║  │ Current Upload:                              │        ║
║  │ video.mp4                                    │        ║
║  │ [████████████░░░░░░░░░░░] 65%               │        ║
║  │ Speed: 5.2 MB/s | 1.3 GB / 2.0 GB           │        ║
║  └──────────────────────────────────────────────┘        ║
║                                                            ║
║  Recent Uploads:                                          ║
║  ✓ movie.mp4 - 2.0 GB - 14:32:15                         ║
║  ✓ photo.jpg - 3.2 MB - 14:28:03                         ║
║                                                            ║
║  Press HOME or RETURN to exit                            ║
╚════════════════════════════════════════════════════════════╝
```

### 4.2 Directory Selection Screen

```
╔════════════════════════════════════════════════════════════╗
║             Select FTP Home Directory                      ║
║                                                            ║
║  Current Path: /storage/emulated/0/                       ║
║                                                            ║
║  ┌──────────────────────────────────────────────┐        ║
║  │  📁 DCIM                                     │        ║
║  │  📁 Download                                 │        ║
║  │ ▶📁 FTPServer                      [SELECTED]│        ║
║  │  📁 Movies                                   │        ║
║  │  📁 Pictures                                 │        ║
║  │  📁 Documents                                │        ║
║  └──────────────────────────────────────────────┘        ║
║                                                            ║
║  [SELECT]  [BACK]                                         ║
╚════════════════════════════════════════════════════════════╝
```

### 4.3 UI Elements Specification

#### Color Scheme
- Background: Dark gray (#1A1A1A)
- Primary text: White (#FFFFFF)
- Secondary text: Light gray (#CCCCCC)
- Accent color: Blue (#2196F3)
- Success: Green (#4CAF50)
- Warning: Orange (#FF9800)
- Progress bar: Blue gradient

#### Typography
- Title: 48sp, Bold
- Headers: 36sp, Semi-bold
- Body text: 28sp, Regular
- Small text: 24sp, Regular

#### Spacing
- Margin: 60dp
- Padding: 40dp
- Element spacing: 32dp

---

## 5. Technical Architecture

### 5.1 Technology Stack

#### Platform
- **Development Framework**: Android SDK (MiTV OS is Android-based)
- **Programming Language**: Java/Kotlin
- **Minimum SDK**: Android 9.0 (API 28) or compatible with MiTV OS 2.9.6

#### FTP Server Library
- **Option 1**: Apache FtpServer (mature, feature-rich)
- **Option 2**: NanoFTPD (lightweight, embedded)
- **Recommended**: Apache MINA FtpServer (Apache FtpServer core)

#### UI Framework
- Android TV Leanback Library
- Custom TV-optimized UI components

### 5.2 Application Architecture

```
┌─────────────────────────────────────────────────┐
│              Presentation Layer                 │
│  (MainActivity, Fragments, Custom Views)        │
└──────────────────┬──────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────┐
│              Business Logic Layer               │
│  (FTPServerManager, FileMonitor, UIController) │
└──────────────────┬──────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────┐
│               Service Layer                     │
│  (FTPService, FileObserverService)             │
└──────────────────┬──────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────┐
│              Data Layer                         │
│  (SharedPreferences, File System)              │
└─────────────────────────────────────────────────┘
```

### 5.3 Key Components

#### FTPService
- Manages FTP server lifecycle
- Runs as Android foreground service
- Handles connections and authentication

#### FileMonitor
- Monitors FTP home directory using FileObserver
- Detects new files and modifications
- Tracks upload progress

#### NetworkManager
- Retrieves device IP address
- Monitors network connectivity
- Handles network changes

#### UploadTracker
- Tracks active uploads
- Calculates progress and speed
- Notifies UI of changes

#### ConfigManager
- Stores user preferences (home directory, port, etc.)
- Manages server configuration

---

## 6. Data Models

### 6.1 ServerConfig
```java
class ServerConfig {
    String homeDirectory;
    int port;
    boolean authenticationEnabled;
    String username;
    String password;
    int maxConnections;
}
```

### 6.2 UploadInfo
```java
class UploadInfo {
    String fileName;
    String filePath;
    long totalSize;
    long uploadedSize;
    float progress;
    long startTime;
    long speed;
    boolean isComplete;
}
```

### 6.3 ServerStatus
```java
class ServerStatus {
    boolean isRunning;
    String ipAddress;
    int port;
    int activeConnections;
    long uptime;
}
```

---

## 7. Implementation Phases

### Phase 1: Basic FTP Server (Week 1)
**Deliverables:**
- Basic Android TV app skeleton
- FTP server integration (library selection and integration)
- Server start/stop functionality
- Basic UI with IP and port display
- Application exit on HOME/RETURN button

**Tasks:**
1. Set up Android TV project structure
2. Integrate FTP server library
3. Implement basic MainActivity with TV-optimized layout
4. Implement NetworkManager for IP detection
5. Implement FTPService for server lifecycle
6. Handle remote control button events
7. Test server connectivity from FTP client

### Phase 2: Directory Selection (Week 2)
**Deliverables:**
- File browser UI for directory selection
- Directory persistence
- Permission handling

**Tasks:**
1. Create directory browser Fragment
2. Implement remote control navigation in file browser
3. Add directory selection logic
4. Implement SharedPreferences for configuration
5. Handle storage permissions
6. Test directory selection and persistence

### Phase 3: Upload Monitoring (Week 3)
**Deliverables:**
- Progress bar display
- Real-time upload tracking
- Transfer speed calculation

**Tasks:**
1. Implement FileObserver for directory monitoring
2. Create UploadTracker component
3. Design and implement progress bar UI
4. Calculate and display transfer speed
5. Update UI in real-time
6. Test with various file sizes

### Phase 4: Upload Notifications (Week 4)
**Deliverables:**
- Upload completion display
- Upload history list
- File information display

**Tasks:**
1. Implement upload completion detection
2. Design notification UI component
3. Display file name, path, and size
4. Implement upload history list (recent uploads)
5. Add timestamp formatting
6. Test notification display and history

### Phase 5: Polish & Optimization (Week 5)
**Deliverables:**
- UI refinements
- Performance optimization
- Error handling
- Documentation

**Tasks:**
1. UI/UX polish (fonts, colors, spacing)
2. Optimize memory usage
3. Implement comprehensive error handling
4. Add logging for debugging
5. Create user documentation
6. Perform end-to-end testing
7. Fix bugs and edge cases

---

## 8. Testing Strategy

### 8.1 Unit Testing
- FTPService lifecycle methods
- NetworkManager IP detection
- UploadTracker calculations
- ConfigManager persistence

### 8.2 Integration Testing
- FTP client connectivity
- File upload end-to-end
- Directory selection flow
- Application exit flow

### 8.3 UI Testing
- Remote control navigation
- UI element visibility
- Progress bar updates
- Notification display

### 8.4 Performance Testing
- Server startup time
- Memory consumption
- Multiple concurrent uploads
- Large file handling (>1GB)

### 8.5 Device Testing
- Test on actual Xiaomi TV
- Test on Android TV emulator
- Test with various FTP clients (FileZilla, WinSCP, etc.)

---

## 9. Configuration & Settings

### 9.1 Default Configuration
```
Port: 2121
Home Directory: /storage/emulated/0/FTPServer/
Authentication: Disabled (Anonymous)
Max Connections: 3
Buffer Size: 8192 bytes
```

### 9.2 Optional Settings (Future Enhancement)
- Custom port configuration
- Username/password authentication
- Connection limit
- Auto-start on TV boot
- Transfer notification sound

---

## 10. Security Considerations

### 10.1 Current Implementation
- FTP server binds to local network interface only
- No WAN access
- Anonymous access by default

### 10.2 Warnings
- Display security warning on first launch
- Inform users about unencrypted FTP protocol
- Recommend using only on trusted networks

### 10.3 Future Enhancements
- FTPS support (FTP over SSL/TLS)
- User authentication
- IP whitelist
- Connection logging

---

## 11. Known Limitations

1. **Protocol**: Uses plain FTP (not FTPS), data is unencrypted
2. **Authentication**: Default anonymous access
3. **Network**: Local network only, no internet access
4. **Permissions**: Requires storage permissions
5. **File System**: Limited to accessible TV storage paths

---

## 12. Future Enhancements (Post-MVP)

1. **SFTP Support**: Secure file transfer protocol
2. **Multiple Protocols**: Add SMB/CIFS support
3. **QR Code**: Generate QR code for easy connection
4. **File Management**: Delete/rename files from UI
5. **Bandwidth Limiting**: Control transfer speed
6. **Schedule**: Auto-start/stop at specific times
7. **Cloud Integration**: Backup to cloud storage
8. **Notification Sound**: Alert when upload completes

---

## 13. Development Resources

### 13.1 Required Tools
- Android Studio (latest version)
- Android TV emulator or physical Xiaomi TV for testing
- FTP client software (FileZilla, WinSCP)
- ADB for debugging

### 13.2 Libraries
- Apache MINA FtpServer: https://mina.apache.org/ftpserver-project/
- Android TV Leanback: androidx.leanback:leanback
- Material Components for TV

### 13.3 Documentation
- Android TV Developer Guide: https://developer.android.com/tv
- FTP Protocol RFC 959: https://www.ietf.org/rfc/rfc959.txt
- Apache FtpServer Documentation

---

## 14. Success Criteria

The application will be considered successful when:

1. ✓ FTP server starts reliably on TV
2. ✓ Users can connect from FTP clients on the same network
3. ✓ IP address and port are clearly displayed
4. ✓ Users can select home directory using remote control
5. ✓ Progress bar updates smoothly during uploads
6. ✓ Upload completion information is displayed accurately
7. ✓ Application exits cleanly on HOME/RETURN button
8. ✓ No crashes during normal operation
9. ✓ Memory usage remains under 50MB
10. ✓ Users can transfer files successfully 100% of the time

---

## 15. Maintenance Plan

### 15.1 Regular Updates
- Security patches
- Bug fixes
- Performance improvements
- MiTV OS compatibility updates

### 15.2 Support
- User feedback collection
- Issue tracking
- Documentation updates

---

## Appendix A: Glossary

- **FTP**: File Transfer Protocol
- **FTPS**: FTP Secure (FTP over SSL/TLS)
- **SFTP**: SSH File Transfer Protocol
- **MiTV OS**: Xiaomi's Android-based TV operating system
- **Leanback**: Android TV UI framework

---

## Appendix B: References

1. Android TV Development: https://developer.android.com/tv
2. FTP Protocol Specification (RFC 959)
3. Apache MINA FtpServer Documentation
4. Android Remote Control Input Handling

---

**End of Specification Document**
