#!/usr/bin/env bash
# Downloads the third-party pieces the Linux bridge builds against (not in the repository):
#   third_party/ngx            NVIDIA DLSS SDK (headers, libnvsdk_ngx.a, libnvidia-ngx-dlss.so.*)
#   third_party/vulkan-headers Khronos Vulkan headers
# Pinned to DLSS SDK v310.9.16, the first release with Linux_x86_64 libraries in this layout.
# Usage: ./fetch-deps.sh   (needs git)
set -euo pipefail
root="$(cd "$(dirname "$0")" && pwd)/third_party"
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
mkdir -p "$root"

git clone --depth 1 --branch v310.9.16 https://github.com/NVIDIA/DLSS.git "$tmp/DLSS"
git clone --depth 1 https://github.com/KhronosGroup/Vulkan-Headers.git "$tmp/Vulkan-Headers"

ngx="$root/ngx"
mkdir -p "$ngx/lib" "$ngx/bin"
cp -r "$tmp/DLSS/include" "$ngx/"
cp "$tmp/DLSS/LICENSE.txt" "$ngx/"
lib="$tmp/DLSS/lib/Linux_x86_64"
cp "$lib/libnvsdk_ngx.a" "$ngx/lib/"
cp "$lib"/rel/libnvidia-ngx-dlss.so.* "$ngx/bin/"

mkdir -p "$root/vulkan-headers"
cp -r "$tmp/Vulkan-Headers/include" "$root/vulkan-headers/"
echo "third_party ready"
