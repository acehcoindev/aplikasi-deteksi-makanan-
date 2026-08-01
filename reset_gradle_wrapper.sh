#!/usr/bin/env bash
set -e

echo "=========================================================="
echo " Food Recognizer - Gradle Wrapper Reset & Audit Script"
echo "=========================================================="

# 1. Force directory creation
echo "[1/5] Ensuring wrapper directories exist..."
mkdir -p android/gradle/wrapper
mkdir -p gradle/wrapper
echo "  └─ [✓] Directories verified: android/gradle/wrapper & gradle/wrapper"

# 2. Reset / Update gradle-wrapper.properties to Gradle 7.5
echo "[2/5] Configuring gradle-wrapper.properties for Gradle 7.5..."
PROPS_CONTENT="distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-7.5-all.zip
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists"

echo "$PROPS_CONTENT" > android/gradle/wrapper/gradle-wrapper.properties
echo "$PROPS_CONTENT" > gradle/wrapper/gradle-wrapper.properties
echo "  └─ [✓] gradle-wrapper.properties set to Gradle 7.5 in both android/ and root locations."

# 3. Verify / Sync gradle-wrapper.jar
echo "[3/5] Verifying and syncing gradle-wrapper.jar..."
ANDROID_JAR="android/gradle/wrapper/gradle-wrapper.jar"
ROOT_JAR="gradle/wrapper/gradle-wrapper.jar"

if [ -f "$ANDROID_JAR" ]; then
    cp -f "$ANDROID_JAR" "$ROOT_JAR"
    echo "  └─ [✓] Copied existing gradle-wrapper.jar to root gradle/wrapper/"
elif [ -f "$ROOT_JAR" ]; then
    cp -f "$ROOT_JAR" "$ANDROID_JAR"
    echo "  └─ [✓] Copied existing gradle-wrapper.jar to android/gradle/wrapper/"
else
    echo "  └─ [!] WARNING: gradle-wrapper.jar missing in both locations."
    if command -v gradle >/dev/null 2>&1; then
        echo "     Attempting auto-generation using gradle wrapper..."
        gradle wrapper --gradle-version 7.5 || true
    fi
fi

# 4. Permissions check
echo "[4/5] Setting correct permissions for wrapper files..."
chmod 644 android/gradle/wrapper/gradle-wrapper.jar 2>/dev/null || true
chmod 644 android/gradle/wrapper/gradle-wrapper.properties 2>/dev/null || true
chmod 644 gradle/wrapper/gradle-wrapper.jar 2>/dev/null || true
chmod 644 gradle/wrapper/gradle-wrapper.properties 2>/dev/null || true
if [ -f "gradlew" ]; then chmod +x gradlew; fi
if [ -f "android/gradlew" ]; then chmod +x android/gradlew; fi
echo "  └─ [✓] Permissions updated."

# 5. Git ignore audit
echo "[5/5] Auditing .gitignore for gradle-wrapper.jar exclusion..."
if [ -f ".gitignore" ]; then
    if grep -q "!.*gradle-wrapper.jar" .gitignore; then
        echo "  └─ [✓] .gitignore explicitly forces tracking of gradle-wrapper.jar (!**/gradle-wrapper.jar)."
    else
        echo "  └─ [!] WARNING: Ensure .gitignore explicitly includes '!**/gradle-wrapper.jar'."
    fi
else
    echo "  └─ [✓] No .gitignore restrictions found."
fi

echo "=========================================================="
echo " Wrapper reset complete! Gradle wrapper is aligned to 7.5."
echo "=========================================================="
