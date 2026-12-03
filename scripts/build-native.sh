#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
ROOT="$PWD"; WORK=$(mktemp -d); trap 'rm -rf "$WORK"' EXIT
NDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME}}/ndk/27.2.12479018"
git clone --depth 1 --branch "${BYEDPI_REF:-main}" https://github.com/hufrea/byedpi.git "$WORK/byedpi"
git clone --depth 1 --recursive --branch "${HEV_REF:-main}" https://github.com/heiher/hev-socks5-tunnel.git "$WORK/jni"
mkdir -p app/src/main/assets
{ git -C "$WORK/byedpi" rev-parse HEAD; git -C "$WORK/jni" rev-parse HEAD; git -C "$WORK/jni" submodule status --recursive; } > app/src/main/assets/native-versions.txt
for pair in 'arm64-v8a:aarch64-linux-android' 'armeabi-v7a:armv7a-linux-androideabi'; do
 abi=${pair%%:*}; triple=${pair#*:}; out="$ROOT/app/src/main/jniLibs/$abi"; mkdir -p "$out"
 make -C "$WORK/byedpi" clean
 make -C "$WORK/byedpi" CC="$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/${triple}26-clang" LDFLAGS=-pie
 cp "$WORK/byedpi/ciadpi" "$out/libciadpi.so"
done
(cd "$WORK"; "$NDK/ndk-build" APP_ABI='arm64-v8a armeabi-v7a' APP_PLATFORM=android-26)
for abi in arm64-v8a armeabi-v7a; do cp "$WORK/libs/$abi/libhev-socks5-tunnel.so" "$ROOT/app/src/main/jniLibs/$abi/"; done
mkdir -p "$ROOT/app/src/main/assets/licenses"
for project in byedpi jni; do find "$WORK/$project" -iname 'license*' -type f -not -path '*/.git/*' | while read -r f; do rel=${f#"$WORK/"}; mkdir -p "$ROOT/app/src/main/assets/licenses/$(dirname "$rel")"; cp "$f" "$ROOT/app/src/main/assets/licenses/$rel"; done; done
