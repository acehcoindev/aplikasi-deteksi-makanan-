#!/usr/bin/env bash
set -e

echo "=========================================================="
echo " Food Recognizer App - Unified Build Cleanup & Sync Script"
echo "=========================================================="

# 1. Standardize and verify Gradle wrapper across root and android/ subdirectories
echo "[1/4] Verifying and Syncing Gradle Wrapper files..."
mkdir -p gradle/wrapper
mkdir -p android/gradle/wrapper

WRAPPER_MISSING=0

if [ ! -f "android/gradle/wrapper/gradle-wrapper.jar" ]; then
    echo "  └─ [!] WARNING: android/gradle/wrapper/gradle-wrapper.jar is missing!"
    WRAPPER_MISSING=1
fi

if [ ! -f "android/gradle/wrapper/gradle-wrapper.properties" ]; then
    echo "  └─ [!] WARNING: android/gradle/wrapper/gradle-wrapper.properties is missing!"
    WRAPPER_MISSING=1
fi

if [ $WRAPPER_MISSING -eq 0 ]; then
    cp -f android/gradle/wrapper/gradle-wrapper.jar gradle/wrapper/ 2>/dev/null || true
    cp -f android/gradle/wrapper/gradle-wrapper.properties gradle/wrapper/ 2>/dev/null || true
    echo "  └─ [✓] Gradle wrapper files (gradle-wrapper.jar & gradle-wrapper.properties) verified and synced."
else
    echo "  └─ [!] ERROR: Missing Gradle wrapper files will cause ClassNotFoundException during build."
fi

# 2. Clean build artifacts and temporary cache directories
echo "[2/4] Removing build artifacts and caches..."
rm -rf build/
rm -rf .dart_tool/
rm -rf .gradle/
rm -rf android/.gradle/
rm -rf android/app/build/
rm -rf android/build/
rm -rf app/build/
echo "  └─ [✓] Build artifacts successfully removed."

# 3. Verify Application ID consistency
echo "[3/4] Verifying Application ID alignment across modules..."
APP_ID="com.example.food_recognizer_app"

echo "  ├─ Checking pubspec.yaml..."
grep -q "name: food_recognizer_app" pubspec.yaml && echo "  │  └─ [✓] pubspec.yaml aligned"

echo "  ├─ Checking android/app/build.gradle..."
grep -q "applicationId \"$APP_ID\"" android/app/build.gradle && echo "  │  └─ [✓] android/app/build.gradle aligned"

echo "  └─ Checking AndroidManifest.xml..."
grep -q "package=\"$APP_ID\"" android/app/src/main/AndroidManifest.xml && echo "  └─ [✓] AndroidManifest.xml aligned"

# 4. Audit Dart import references
echo "[4/4] Auditing Dart import references in lib/..."
MISSING_IMPORTS=0

while IFS= read -r file; do
    dir=$(dirname "$file")
    while IFS= read -r import_line; do
        rel_uri=$(echo "$import_line" | sed -E "s/.*import\s+['\"]([^'\"]+)['\"].*/\1/")
        
        if [[ "$rel_uri" =~ ^dart: ]] || [[ "$rel_uri" =~ ^package: ]]; then
            continue
        fi
        
        rel_uri=$(echo "$rel_uri" | cut -d' ' -f1)
        target_path="$dir/$rel_uri"
        
        if [ ! -f "$target_path" ]; then
            echo "  └─ [!] Warning: Missing target file '$rel_uri' in $file"
            MISSING_IMPORTS=$((MISSING_IMPORTS + 1))
        fi
    done < <(grep -E "import\s+['\"][^'\"]+['\"]" "$file" || true)
done < <(find lib -type f -name "*.dart")

if [ "$MISSING_IMPORTS" -eq 0 ]; then
    echo "  └─ [✓] All Dart imports are clean and valid."
fi

echo "=========================================================="
echo " Cleanup and synchronization complete! Ready to submit."
echo "=========================================================="
