#!/bin/bash
# اسکریپت ساخت APK با Termux

echo "📱 نصب ابزارهای لازم..."
pkg update
pkg install openjdk-17 gradle wget unzip -y

echo "📦 دانلود Android SDK..."
wget https://dl.google.com/android/repository/commandlinetools-linux-9477386_latest.zip
unzip commandlinetools-linux-9477386_latest.zip -d android-sdk
export ANDROID_HOME=$HOME/android-sdk
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/bin

echo "🔧 نصب SDK Components..."
sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"

echo "🏗️ ساخت APK..."
cd GoldWidget
./gradlew assembleDebug

echo "✅ APK آماده است:"
ls -lh app/build/outputs/apk/debug/app-debug.apk
