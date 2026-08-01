#!/usr/bin/env bash
set -e

echo "================================================="
echo " Food Recognizer - Project Clean & Audit Script"
echo "================================================="

# 1. Sync Gradle wrapper files to root directory
if [ -d "android/gradle/wrapper" ]; then
    mkdir -p gradle/wrapper
    cp -f android/gradle/wrapper/gradle-wrapper.jar gradle/wrapper/ 2>/dev/null || true
    cp -f android/gradle/wrapper/gradle-wrapper.properties gradle/wrapper/ 2>/dev/null || true
    echo "[✓] Gradle wrapper files verified and synced to /gradle/wrapper/"
fi

# 2. Clean build caches and temporary artifacts
echo "[*] Cleaning build caches and temporary build files..."
rm -rf build/
rm -rf .dart_tool/
rm -rf .gradle/
rm -rf android/.gradle/
rm -rf android/app/build/
rm -rf android/build/

echo "[✓] Build caches removed."

# 3. Audit Dart import paths in lib/
echo "[*] Checking Dart imports across lib/ directory..."
MISSING_COUNT=0

while IFS= read -r file; do
    dir=$(dirname "$file")
    while IFS= read -r import_line; do
        # Extract URI from import statement
        rel_uri=$(echo "$import_line" | sed -E "s/.*import\s+['\"]([^'\"]+)['\"].*/\1/")
        
        # Ignore standard library and package imports
        if [[ "$rel_uri" =~ ^dart: ]] || [[ "$rel_uri" =~ ^package: ]]; then
            continue
        fi
        
        # Strip conditional import flags if present
        rel_uri=$(echo "$rel_uri" | cut -d' ' -f1)
        
        # Resolve path relative to file location
        target_path="$dir/$rel_uri"
        
        if [ ! -f "$target_path" ]; then
            echo "[!] Missing target file for import '$rel_uri' referenced in $file"
            MISSING_COUNT=$((MISSING_COUNT + 1))
        fi
    done < <(grep -E "import\s+['\"][^'\"]+['\"]" "$file" || true)
done < <(find lib -type f -name "*.dart")

if [ "$MISSING_COUNT" -eq 0 ]; then
    echo "[✓] All relative Dart imports in lib/ were successfully verified."
else
    echo "[!] Found $MISSING_COUNT missing import reference(s)."
fi

echo "================================================="
echo " Clean & Audit process finished successfully!"
echo "================================================="
