#!/bin/bash

# Script to build the iG26 Android application

echo "Building iG26 Android Application..."

# Make sure gradlew is executable
chmod +x ./gradlew

# Build the debug APK
echo "Building debug APK..."
./gradlew assembleDebug

if [ $? -eq 0 ]; then
    echo "Build successful!"
    echo "APK location: /workspace/android/app/build/outputs/apk/debug/app-debug.apk"
    echo "You can install it on your device using:"
    echo "adb install app/build/outputs/apk/debug/app-debug.apk"
else
    echo "Build failed!"
    exit 1
fi