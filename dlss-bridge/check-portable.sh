#!/usr/bin/env bash
# Fails if the library needs a newer glibc than 2.31 or links anything but libc/libdl/libpthread/libm.
set -euo pipefail
lib="${1:?usage: check-portable.sh path/to/libsiris.so}"
max=2.31
newest="$(objdump -T "$lib" | grep -o 'GLIBC_[0-9.]*' | sed 's/GLIBC_//' | sort -V | tail -1)"
echo "highest GLIBC symbol version: ${newest:-none}"
if [ -n "$newest" ] && [ "$(printf '%s\n%s\n' "$newest" "$max" | sort -V | tail -1)" != "$max" ]; then
    echo "needs glibc $newest, newer than $max" >&2
    exit 1
fi
needed="$(readelf -d "$lib" | sed -n 's/.*(NEEDED).*\[\(.*\)\]/\1/p')"
echo "NEEDED: $(echo $needed)"
bad="$(echo "$needed" | grep -vE '^(libc\.so\.6|libdl\.so\.2|libpthread\.so\.0|libm\.so\.6|ld-linux-x86-64\.so\.2)$' || true)"
if [ -n "$bad" ]; then
    echo "unexpected NEEDED entries: $bad" >&2
    exit 1
fi
if readelf -d "$lib" | grep -E 'RPATH|RUNPATH' | grep -q /nix/store; then
    echo "RPATH points into /nix/store" >&2
    exit 1
fi
echo "portable"
