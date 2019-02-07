#!/bin/sh

VERSION=$1

FIRMWARE_DIR=/usr/lib/seluxit/otau/version

if [ -z $VERSION ]; then
    echo "Please suply version string"
    exit 1
fi

if [ -e $FIRMWARE_DIR/$VERSION ]; then
    echo "OK"
else
    echo "NO"
fi
