package org.team11785.starforge.swerve.io.rev;

import com.revrobotics.REVLibError;
import com.revrobotics.spark.SparkBase;
import org.team11785.starforge.hardware.rev.AbsoluteEncoderReader;
import org.team11785.starforge.hardware.rev.SparkConfigFactory;
import org.team11785.starforge.hardware.rev.SparkConfigTarget;
import org.team11785.starforge.hardware.rev.SparkFeedbackReader;
import org.team11785.starforge.hardware.rev.SparkRetry;

/**
 * MAXSwerve: a through-bore on the steer Spark's data port, read in module radians (-π, π]. The
 * Spark steers on it directly, so there is nothing to seed and the steer angle is the absolute one.
 */
public class DataPortSteerEncoder implements SteerAbsoluteEncoder {
  private static final double ON_THE_MODULE_SHAFT = 1.0;

  private final double offsetRotations;
  private final boolean inverted;
  private SparkBase steer;
  private SparkFeedbackReader reader;
  private double absoluteRadians = 0.0;
  private boolean connected = false;

  /**
   * @param offsetRotations added to the raw reading so 0 points the wheel forward
   */
  public DataPortSteerEncoder(double offsetRotations, boolean inverted) {
    this.offsetRotations = offsetRotations;
    this.inverted = inverted;
  }

  @Override
  public void configureSteer(SparkConfigTarget steerConfig) {
    SparkConfigFactory.absoluteFeedback(
        steerConfig, offsetRotations, inverted, ON_THE_MODULE_SHAFT);
  }

  @Override
  public SparkFeedbackReader steerFeedback(SparkBase steerSpark, SparkRetry retry) {
    steer = steerSpark;
    reader = new AbsoluteEncoderReader(steerSpark.getAbsoluteEncoder());
    return reader;
  }

  @Override
  public void sample() {
    absoluteRadians = reader.position();
    connected = steer.getLastError() == REVLibError.kOk;
  }

  @Override
  public double absoluteRadians() {
    return absoluteRadians;
  }

  @Override
  public boolean connected() {
    return connected;
  }
}
