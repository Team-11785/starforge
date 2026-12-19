package org.team11785.starforge.hardware.rev;

/** Which REV motor controller sits on a CAN id. */
public enum SparkControllerType {
  SPARK_MAX("SPARK MAX"),
  SPARK_FLEX("SPARK Flex");

  private final String displayName;

  SparkControllerType(String displayName) {
    this.displayName = displayName;
  }

  /** The name the drive team sees in alerts. */
  public String displayName() {
    return displayName;
  }
}
