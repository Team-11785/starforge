package org.team11785.starforge.swerve;

/** What the drive does on its own while no command gives it a velocity. */
enum StopRequest {
  /** Nothing: a command is driving, or something else has the modules. */
  NONE,
  /** Brakes to a standstill and stays there. */
  STOP,
  /** Brakes to a standstill, then crosses the wheels. */
  CROSS_WHEN_STOPPED,
  /** Stands still with the wheels crossed. */
  CROSSED
}
