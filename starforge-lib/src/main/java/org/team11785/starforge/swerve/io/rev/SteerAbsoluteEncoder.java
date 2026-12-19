package org.team11785.starforge.swerve.io.rev;

import com.revrobotics.spark.SparkBase;
import org.team11785.starforge.hardware.rev.SparkConfigTarget;
import org.team11785.starforge.hardware.rev.SparkFeedbackReader;
import org.team11785.starforge.hardware.rev.SparkRetry;

/**
 * Where a Spark module's absolute angle comes from, and what the steer Spark closes its loop on.
 */
public interface SteerAbsoluteEncoder {
  /** Adds what the steer Spark needs for this encoder to its configuration. */
  void configureSteer(SparkConfigTarget steerConfig);

  /** After the steer Spark is configured: its angle in module radians, ready to steer on. */
  SparkFeedbackReader steerFeedback(SparkBase steer, SparkRetry retry);

  /** Called once per loop before the readings below. */
  void sample();

  double absoluteRadians();

  boolean connected();
}
