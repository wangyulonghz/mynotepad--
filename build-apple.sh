#!/bin/bash
# Build script for Apple Silicon (ARM64) only

set -e

echo "=== Building mynotepad for Apple Silicon (ARM64) ==="

# 1. Build Rust core for aarch64-apple-darwin
echo ">>> Building Rust core library..."
cd rust-core

# Ensure we're building for aarch64
export CARGO_TARGET_AARCH64_APPLE_DARWIN_LINKER="cc"
cargo build --release --target aarch64-apple-darwin

# Copy the dylib to the resources directory
mkdir -p ../kotlin-ui/composeApp/src/desktopMain/resources
cp target/aarch64-apple-darwin/release/libmynotepad_core.dylib ../kotlin-ui/composeApp/src/desktopMain/resources/

echo ">>> Rust core built successfully"

# 2. Build Kotlin app
echo ">>> Building Kotlin application..."
cd ../kotlin-ui

# Use system Gradle if available, otherwise use wrapper
if command -v gradle &> /dev/null; then
    GRADLE_CMD="gradle"
else
    GRADLE_CMD="$HOME/.gradle/wrapper/dists/gradle-7.6-all/276o5fb4f8sxlf4oqzc65yp6q/gradle-7.6/bin/gradle"
fi

export JAVA_HOME=$(/usr/libexec/java_home)
$GRADLE_CMD :composeApp:packageDmg --no-daemon

echo ">>> Build complete!"
echo ">>> DMG file: composeApp/build/compose/binaries/main/dmg/"
ls -lh composeApp/build/compose/binaries/main/dmg/ 2>/dev/null || echo "Check build output directory"
