#!/bin/sh
set -eu

catalog_url="${COMIC_VINE_PROXY_URL:-$(cat "$(dirname "$0")/../../catalog.url")}"
case "$catalog_url" in
    https://*) ;;
    *) echo 'Set COMIC_VINE_PROXY_URL to the HTTPS catalog endpoint in the Xcode Cloud workflow.' >&2; exit 1 ;;
esac

if /usr/libexec/java_home -v 17 >/dev/null 2>&1; then
    exit 0
fi

case "$(uname -m)" in
    arm64) jdk_arch=aarch64 ;;
    x86_64) jdk_arch=x64 ;;
    *) echo 'Unsupported JDK architecture.' >&2; exit 1 ;;
esac

jdk_path="$CI_DERIVED_DATA_PATH/infinity-index-jdk"
mkdir -p "$jdk_path"
archive="$(mktemp)"
trap 'rm -f "$archive"' EXIT
curl --fail --silent --show-error --location --retry 3 \
    "https://api.adoptium.net/v3/binary/latest/17/ga/mac/$jdk_arch/jdk/hotspot/normal/eclipse" \
    --output "$archive"
tar xzf "$archive" --strip-components=1 -C "$jdk_path"
test -x "$jdk_path/Contents/Home/bin/java"
