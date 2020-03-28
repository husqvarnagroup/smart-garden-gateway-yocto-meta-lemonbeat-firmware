#!/bin/sh
#
# This tool installs downgrade rules for the most recent FOTA images. It is
# designed to make FOTA loop testing as simple as possible.
#
# Usage:
#  ./fota-loop.sh [--uninstall]

set -eu -o pipefail

readonly version_dir=/usr/share/gardena/firmware/otau/version
readonly version_loop_dir="${version_dir}_loop"

cd "${version_loop_dir}"

if [ $# -eq 1 ]; then
  if [ "$1" != "--uninstall" ]; then
    echo "Usage: $(basename "$0") [--uninstall]" >&2
    exit 1
  fi
  for n in Gardena-*; do
    rm -rf "../version/$n";
  done
else
  cp -rpa Gardena-* "${version_dir}"/
fi

# Restart shadoway if running (or an approximation of "running")
if systemctl is-active --quiet shadoway.service; then
  systemctl restart shadoway.service
fi
