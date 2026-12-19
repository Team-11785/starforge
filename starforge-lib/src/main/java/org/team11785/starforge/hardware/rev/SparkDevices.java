package org.team11785.starforge.hardware.rev;

import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.SparkFlex;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig;
import com.revrobotics.spark.config.SparkFlexConfig;
import com.revrobotics.spark.config.SparkMaxConfig;

/** Creates the REVLib objects for a {@link SparkControllerType}. Every REV motor is brushless. */
public final class SparkDevices {
  private SparkDevices() {}

  public static SparkBase create(SparkControllerType type, int canId) {
    return switch (type) {
      case SPARK_MAX -> new SparkMax(canId, MotorType.kBrushless);
      case SPARK_FLEX -> new SparkFlex(canId, MotorType.kBrushless);
    };
  }

  public static SparkBaseConfig newConfig(SparkControllerType type) {
    return switch (type) {
      case SPARK_MAX -> new SparkMaxConfig();
      case SPARK_FLEX -> new SparkFlexConfig();
    };
  }

  /** What the drive team sees in alerts, e.g. {@code "Elevator SPARK Flex"}. */
  public static String kind(String role, SparkControllerType type) {
    return role + " " + type.displayName();
  }
}
