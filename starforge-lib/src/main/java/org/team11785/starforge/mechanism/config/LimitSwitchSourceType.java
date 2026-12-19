package org.team11785.starforge.mechanism.config;

/**
 * Where a motor controller reads one hardware limit from. The Talon FX takes every source but
 * {@link #SPARK_DATA_PORT}; a Spark takes only that one.
 */
public enum LimitSwitchSourceType {
  DISABLED,
  /** The switch wired to the Talon FX's own limit pins (through a breakout board). */
  TALON_PIN,
  REMOTE_CANDI_S1,
  REMOTE_CANDI_S2,
  REMOTE_CANCODER,
  REMOTE_CANRANGE,
  /** The switch wired to a SPARK MAX or SPARK Flex data port (forward and reverse pins). */
  SPARK_DATA_PORT
}
