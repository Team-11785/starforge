package org.team11785.starforge.hardware.rev;

import com.revrobotics.REVLibError;
import com.revrobotics.spark.SparkBase;

/** A Spark's feedback position, checked against the Spark's last error, for the odometry thread. */
public class SparkPositionReading implements SparkReading {
  private final SparkBase spark;
  private final SparkFeedbackReader feedback;

  public SparkPositionReading(SparkBase spark, SparkFeedbackReader feedback) {
    this.spark = spark;
    this.feedback = feedback;
  }

  @Override
  public double read() {
    return feedback.position();
  }

  @Override
  public boolean lastReadOk() {
    return spark.getLastError() == REVLibError.kOk;
  }
}
