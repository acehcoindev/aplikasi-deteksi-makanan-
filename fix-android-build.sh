#!/usr/bin/env bash
set -e

echo "=========================================================="
echo " Food Recognizer App - Gradle Wrapper & Build Fix Script"
echo "=========================================================="

# Define paths
ANDROID_WRAPPER_DIR="android/gradle/wrapper"
ROOT_WRAPPER_DIR="gradle/wrapper"

ANDROID_JAR="${ANDROID_WRAPPER_DIR}/gradle-wrapper.jar"
ANDROID_PROPS="${ANDROID_WRAPPER_DIR}/gradle-wrapper.properties"

ROOT_JAR="${ROOT_WRAPPER_DIR}/gradle-wrapper.jar"
ROOT_PROPS="${ROOT_WRAPPER_DIR}/gradle-wrapper.properties"

mkdir -p "$ANDROID_WRAPPER_DIR"
mkdir -p "$ROOT_WRAPPER_DIR"

echo "[1/3] Checking Gradle Wrapper files..."

MISSING_JAR=0
if [ ! -f "$ANDROID_JAR" ] && [ ! -f "$ROOT_JAR" ]; then
    MISSING_JAR=1
fi

if [ $MISSING_JAR -eq 1 ]; then
    echo "[!] WARNING: gradle-wrapper.jar is missing from both android/ and root directories!"
    echo "[*] Attempting to recreate Gradle wrapper using system gradle..."
    
    if command -v gradle >/dev/null 2>&1; then
        echo "  └─ Running: gradle wrapper --gradle-version 7.5"
        gradle wrapper --gradle-version 7.5 || true
    else
        echo "  └─ [!] 'gradle' CLI tool not found in current environment."
    fi

    # Re-check if generated
    if [ ! -f "$ANDROID_JAR" ] && [ ! -f "$ROOT_JAR" ]; then
        echo "  └─ [!] Could not auto-generate gradle-wrapper.jar."
        echo "  └─ [!] RESTORATION SUGGESTION: Restore 'android/gradle/wrapper/gradle-wrapper.jar' from git history or copy from a standard Flutter template."
    fi
else
    echo "  └─ [✓] gradle-wrapper.jar found."
fi

# 2. Sync files between android/gradle/wrapper/ and gradle/wrapper/
echo "[2/3] Synchronizing Gradle Wrapper across project locations..."

if [ -f "$ANDROID_JAR" ]; then
    cp -f "$ANDROID_JAR" "$ROOT_JAR"
    echo "  ├─ [✓] Synced $ANDROID_JAR -> $ROOT_JAR"
elif [ -f "$ROOT_JAR" ]; then
    cp -f "$ROOT_JAR" "$ANDROID_JAR"
    echo "  ├─ [✓] Synced $ROOT_JAR -> $ANDROID_JAR"
fi

if [ -f "$ANDROID_PROPS" ]; then
    cp -f "$ANDROID_PROPS" "$ROOT_PROPS"
    echo "  └─ [✓] Synced $ANDROID_PROPS -> $ROOT_PROPS"
elif [ -f "$ROOT_PROPS" ]; then
    cp -f "$ROOT_PROPS" "$ANDROID_PROPS"
    echo "  └─ [✓] Synced $ROOT_PROPS -> $ANDROID_PROPS"
fi

# 3. Final status report
echo "[3/3] Final status check:"
if [ -f "$ANDROID_JAR" ] && [ -f "$ROOT_JAR" ]; then
    echo "  └─ [✓] SUCCESS: Gradle wrapper jar is verified and synced."
else
    echo "  └─ [!] ERROR: gradle-wrapper.jar is still missing. Please ensure it is present before running Gradle tasks."
fi

echo "=========================================================="
echo " Fix script completed."
echo "=========================================================="
