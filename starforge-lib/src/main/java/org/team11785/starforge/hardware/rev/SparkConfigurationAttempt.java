package org.team11785.starforge.hardware.rev;

import com.revrobotics.PersistMode;
import com.revrobotics.REVLibError;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.config.SparkBaseConfig;

/**
 * Applies a whole configuration, resetting the safe parameters first so nothing left over from an
 * earlier program survives, and persisting it so a Spark that browns out mid-match comes back
 * configured. REVLib throws for errors it considers fatal (an invalid parameter); that becomes a
 * failed attempt so the alarm names it instead of the robot program crashing.
 */
public class SparkConfigurationAttempt implements SparkAttempt {
  private final SparkBase spark;
  private final SparkBaseConfig configuration;

  public SparkConfigurationAttempt(SparkBase spark, SparkBaseConfig configuration) {
    this.spark = spark;
    this.configuration = configuration;
  }

  @Override
  public REVLibError attempt() {
    try {
      return spark.configure(
          configuration, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    } catch (IllegalStateException fatal) {
      return REVLibError.kError;
    }
  }
}
