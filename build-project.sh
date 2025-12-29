#!/bin/bash

# Exit on any error
set -e

echo "Building TV FTP Server..."

# Check for JAVA_HOME
if [ -z "$JAVA_HOME" ]; then
    echo "Warning: JAVA_HOME is not set. Using default java."
fi

# Clean and Build
echo "Cleaning and building the project..."
./gradlew clean assembleDebug

# Check if build was successful
if [ $? -eq 0 ]; then
    echo "--------------------------------------------------"
    echo "Build Successful!"
    echo "APK Location: app/build/outputs/apk/debug/tv-ftp-server.apk"
    echo "--------------------------------------------------"
    
    # Prompt for installation if a device is connected
    ADB_DEVICES=$(adb devices | grep -v "List of devices" | grep "device" | wc -l)
    if [ $ADB_DEVICES -gt 0 ]; then
        read -p "A device is connected. Do you want to install the APK? (y/n) " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            echo "Installing APK..."
            adb install -r app/build/outputs/apk/debug/tv-ftp-server.apk
            echo "Installation complete."
        fi
    else
        echo "No devices connected via ADB. Skip installation."
    fi
else
    echo "Build Failed!"
    exit 1
fi
