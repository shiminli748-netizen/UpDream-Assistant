#!/bin/bash
set -e

PROJECT_DIR="/workspace/UpDream-Assistant"
BUILD_DIR="$PROJECT_DIR/build_manual"
ANDROID_SDK="/workspace/android-sdk"
BUILD_TOOLS="$ANDROID_SDK/build-tools/36.0.0"
PLATFORM="$ANDROID_SDK/platforms/android-36"
ANDROID_JAR="$PLATFORM/android.jar"

rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR/gen"
mkdir -p "$BUILD_DIR/obj"
mkdir -p "$BUILD_DIR/apk"

echo "=== Step 1: Compile resources ==="
$BUILD_TOOLS/aapt2 compile --dir "$PROJECT_DIR/app/src/main/res" -o "$BUILD_DIR/compiled_resources.zip"

echo "=== Step 2: Link resources and generate R.java ==="
$BUILD_TOOLS/aapt2 link \
    -o "$BUILD_DIR/apk/resources.apk" \
    -I "$ANDROID_JAR" \
    --manifest "$PROJECT_DIR/app/src/main/AndroidManifest.xml" \
    --java "$BUILD_DIR/gen" \
    --custom-package com.updream.assistant \
    --min-sdk-version 28 \
    --target-sdk-version 34 \
    --auto-add-overlay \
    $BUILD_DIR/compiled_resources.zip

echo "=== Step 3: Compile Java sources ==="
find "$BUILD_DIR/gen" -name "*.java" > "$BUILD_DIR/sources.txt"
find "$PROJECT_DIR/app/src/main/java" -name "*.java" >> "$BUILD_DIR/sources.txt"

javac \
    --release 17 \
    -classpath "$ANDROID_JAR" \
    -d "$BUILD_DIR/obj" \
    @"$BUILD_DIR/sources.txt" \
    -J-Xmx1024m

echo "=== Step 4: Convert to DEX ==="
$BUILD_TOOLS/d8 \
    --lib "$ANDROID_JAR" \
    --min-api 28 \
    --output "$BUILD_DIR/apk" \
    $(find "$BUILD_DIR/obj" -name "*.class")

echo "=== Step 5: Package APK ==="
cp "$BUILD_DIR/apk/resources.apk" "$BUILD_DIR/updream-unsigned.apk"
cd "$BUILD_DIR/apk"
zip -j "$BUILD_DIR/updream-unsigned.apk" classes.dex
cd "$PROJECT_DIR"

echo "=== Step 6: Sign APK ==="
$BUILD_TOOLS/apksigner sign \
    --ks "$PROJECT_DIR/app/release.keystore" \
    --ks-pass pass:updream2025 \
    --key-pass pass:updream2025 \
    --min-sdk-version 28 \
    --out "$PROJECT_DIR/UpDream-Assistant-v1.0.0.apk" \
    "$BUILD_DIR/updream-unsigned.apk"

echo "=== Build Complete ==="
ls -la "$PROJECT_DIR/UpDream-Assistant-v1.0.0.apk"
