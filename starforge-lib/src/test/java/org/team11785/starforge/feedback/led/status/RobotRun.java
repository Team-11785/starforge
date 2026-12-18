package org.team11785.starforge.feedback.led.status;

import java.util.List;

/** A robot run's LED frames and the battery and alert inputs it logged. */
record RobotRun(List<String> frames, BatteryInputsTape batteryTape, AlertInputsTape alertTape) {}
