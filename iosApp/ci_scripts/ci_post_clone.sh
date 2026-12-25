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
package="amazon-corretto-17-$jdk_arch-macos-jdk.tar.gz"
download() {
    curl --fail --silent --show-error --location --retry 3 \
        "https://corretto.aws/downloads/$1/$package"
}
download latest > "$archive"
checksum="$(download latest_sha256)"
printf '%s  %s\n' "${checksum%%[[:space:]]*}" "$archive" | shasum -a 256 -c -
tar xzf "$archive" --strip-components=1 -C "$jdk_path"
"$jdk_path/Contents/Home/bin/java" -version
