package org.team11785.starforge.feedback.led.io;

/** Where one segment lives on the CANdle: its animation slot, LED range and send memory. */
record SegmentTarget(
    int slot, int firstLed, int firstPixel, int length, CandleSegmentMemory memory) {}
