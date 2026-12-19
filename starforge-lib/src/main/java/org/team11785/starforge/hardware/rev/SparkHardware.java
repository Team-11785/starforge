package org.team11785.starforge.hardware.rev;

/**
 * The controller and motor on each CAN id of a mechanism. The leader and its follower are the same.
 */
public record SparkHardware(SparkControllerType controller, SparkMotorType motor) {
  public static SparkHardware sparkMaxNeo() {
    return new SparkHardware(SparkControllerType.SPARK_MAX, SparkMotorType.NEO);
  }

  public static SparkHardware sparkMaxNeo550() {
    return new SparkHardware(SparkControllerType.SPARK_MAX, SparkMotorType.NEO_550);
  }

  public static SparkHardware sparkFlexVortex() {
    return new SparkHardware(SparkControllerType.SPARK_FLEX, SparkMotorType.NEO_VORTEX);
  }
}
