# Xiaomi TV FTP Server - Application Specification

## Document Information
- **Version**: 1.1 (Updated)
- **Date**: December 30, 2025
- **Project**: TV FTP Server for Xiaomi TV
- **Target Platform**: MiTV OS 2.9.6 (Android 9-11)

---

## 1. Project Overview

### 1.1 Purpose
Develop an FTP server application that runs natively on Xiaomi TV, allowing users to transfer files to/from the TV over the local network.

### 1.2 Target Device Specifications
- **Processor**: Cortex A55 4 cores
- **Operating System**: MiTV OS 2.9.6
- **Architecture**: ARM64

### 1.3 Implementation Status
- **Phase 1 (Basic FTP Server)**: ✅ COMPLETED
- **Phase 2 (Directory Selection)**: ⏳ PENDING
- **Phase 3 (Upload Monitoring)**: ⏳ PENDING
- **Phase 4 (Upload Notifications)**: ⏳ PENDING
- **Phase 5 (Polish)**: ⏳ PENDING

---

## 2. Functional Requirements (Updated)

### 2.1 Core Features (Phase 1 Result)

#### 2.1.1 FTP Server Management
- **FR-001**: The application starts an FTP server instance on launch.
- **FR-002**: The server binds to port 2121.
- **FR-003**: The server supports standard FTP protocol (Apache MINA).
- **FR-005**: The server stops gracefully when the application exits.

#### 2.1.2 UI & Network
- **FR-006**: Displays TV's IP address.
- **FR-009**: Displays connection status (Running/Stopped) with color-coded indicators.

#### 2.1.3 Storage & Permissions (Technical Solution)
- **FR-011**: Default home directory set to `/storage/emulated/0/FTPServer/` for visibility.
- **FR-012**: Implementation uses `MANAGE_EXTERNAL_STORAGE` (All Files Access) to bypass Scoped Storage limitations on MiTV OS.

---

## 3. Technical Implementation Details (Phase 1 Learnings)

### 3.1 Launcher Visibility
To ensure the app icon appears on all Xiaomi TV launcher versions (PatchWall and standard Android TV), the manifest uses dual categories:
- `android.intent.category.LAUNCHER`
- `android.intent.category.LEANBACK_LAUNCHER`

### 3.2 Stability (Theme)
Since the app uses `AppCompatActivity`, the theme inherits from `Theme.AppCompat.NoActionBar` instead of raw `Theme.Leanback` to prevent `IllegalStateException` crashes.

### 3.3 Storage Access
On Android 11+ (MiTV OS 2.9.6 updates), standard permissions are insufficient. The app now:
1. Requests `MANAGE_EXTERNAL_STORAGE`.
2. Redirects users to the System "All Files Access" settings page.
3. Automatically creates the `/sdcard/FTPServer` folder once access is granted.

### 3.4 Service
- Runs as a `ForegroundService` with `foregroundServiceType="dataSync"`.
- Persistent notification ensures the server isn't killed by the TV's memory manager.

---

## 4. Remaining Implementation Phases

### Phase 2: Directory Selection
- Implement a remote-navigable file browser.
- Allow users to select any writeable folder on internal or external storage.
- Persist selection using SharedPreferences.

### Phase 3: Upload Monitoring
- Implement `FileObserver` to detect incoming data.
- Add real-time progress bar and speed display.

### Phase 4: Upload Notifications
- Display completion details (file name, size, time).
- Maintain a session-based upload history list.

---

**End of Phase 1 - Deployment Successful**
