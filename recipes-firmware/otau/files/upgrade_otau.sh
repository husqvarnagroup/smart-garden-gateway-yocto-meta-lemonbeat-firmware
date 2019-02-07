#!/bin/sh

DEVICE=$1
VERSION=$2
RSSI=$3

SCRIPT_DIR=/usr/lib/seluxit/otau
FIRMWARE_DIR=$SCRIPT_DIR/version
FIRMWARE_NAME=firmware.bin
CONVERTER=/usr/lib/seluxit/control/converter

if [ -z $DEVICE ]; then
    echo "Please suply device address as first parameter"
    exit 1
fi

if [ -z $VERSION ]; then
   echo "Please suply version as second parameter"
   exit 1
fi

if [ -e $FIRMWARE_DIR/$VERSION/$FIRMWARE_NAME ]; then
    if [ ! -z $RSSI ]; then
        $SCRIPT_DIR/upload.pl -device $DEVICE -file $FIRMWARE_DIR/$VERSION/$FIRMWARE_NAME -converter $CONVERTER -silent -delay 1 -noping -rssi $RSSI
    else
        $SCRIPT_DIR/upload.pl -device $DEVICE -file $FIRMWARE_DIR/$VERSION/$FIRMWARE_NAME -converter $CONVERTER -silent -delay 1 -noping
    fi

    if [ $? -eq 0 ]; then
        echo "OK"
    fi
else
    echo "Can't find any otau files for version $VERSION at $FIRMWARE_DIR/$VERSION/$FIRMWARE_NAME"
    exit 1
fi
