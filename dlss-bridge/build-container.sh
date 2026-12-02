#!/usr/bin/env bash
# Builds out/libsiris.so in an old-glibc container so it loads on ordinary distros, then checks it.
# Needs docker and JAVA_HOME (only jni.h is used from it). Run fetch-deps.sh first.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
: "${JAVA_HOME:?set JAVA_HOME to a JDK 25}"
docker run --rm \
    -v "$here":/src -v "$JAVA_HOME":/jdk:ro -e JAVA_HOME=/jdk \
    -e HOST_UID="$(id -u)" -e HOST_GID="$(id -g)" -w /src ubuntu:20.04 bash -c '
        set -e
        apt-get update -qq
        DEBIAN_FRONTEND=noninteractive apt-get install -y -qq --no-install-recommends build-essential cmake
        cmake -S . -B build/container -DCMAKE_BUILD_TYPE=Release
        cmake --build build/container -j"$(nproc)"
        chown -R "$HOST_UID:$HOST_GID" build out
    '
"$here/check-portable.sh" "$here/out/libsiris.so"
