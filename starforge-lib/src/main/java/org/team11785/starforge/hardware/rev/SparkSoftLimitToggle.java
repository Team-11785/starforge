package org.team11785.starforge.hardware.rev;

import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.config.SparkBaseConfig;

/**
 * Sends only the two soft-limit enable flags, without waiting for the Spark to answer, so it never
 * blocks the loop. Both configs are built once.
 */
public class SparkSoftLimitToggle implements SoftLimitSwitch {
  private final SparkBase spark;
  private final SparkBaseConfig enable;
  private final SparkBaseConfig disable;

  public SparkSoftLimitToggle(SparkBase spark, SparkControllerType type) {
    this.spark = spark;
    enable = flags(type, true);
    disable = flags(type, false);
  }

  @Override
  public void enableSoftLimits(boolean enabled) {
    spark.configureAsync(
        enabled ? enable : disable,
        ResetMode.kNoResetSafeParameters,
        PersistMode.kNoPersistParameters);
  }

  private static SparkBaseConfig flags(SparkControllerType type, boolean enabled) {
    SparkBaseConfig config = SparkDevices.newConfig(type);
    config.softLimit.forwardSoftLimitEnabled(enabled).reverseSoftLimitEnabled(enabled);
    return config;
  }
}
