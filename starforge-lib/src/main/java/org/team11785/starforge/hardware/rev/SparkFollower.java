package org.team11785.starforge.hardware.rev;

import com.revrobotics.REVLibError;
import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.config.SparkBaseConfig;
import edu.wpi.first.math.filter.Debouncer;
import edu.wpi.first.math.filter.Debouncer.DebounceType;
import org.team11785.starforge.mechanism.config.CanMotorIds;

/**
 * A Spark that copies the leader's applied output, read from the leader's status 0 frame; keep that
 * frame fast ({@link SparkSignalPeriods#outputPeriodMs()}) or the follower lags.
 */
public class SparkFollower implements SparkFollowerMotor {
  private static final double DISCONNECT_DEBOUNCE_SECONDS = 0.5;
  private static final String APPLY_CONFIGURATION = "applying the configuration";
  private static final String FOLLOWER_ROLE = " follower";

  private final SparkBase spark;
  private final Debouncer connectedDebounce =
      new Debouncer(DISCONNECT_DEBOUNCE_SECONDS, DebounceType.kFalling);
  private double statorCurrentAmps = 0.0;
  private double temperatureCelsius = 0.0;
  private boolean connected = false;

  public SparkFollower(SparkGroupSpec spec, SparkSettings settings) {
    CanMotorIds ids = spec.motors().ids();
    SparkControllerType type = spec.hardware().controller();
    spark = SparkDevices.create(type, ids.followerId());
    SparkBaseConfig config = SparkDevices.newConfig(type);
    SparkConfigFactory.follower(new SparkBaseConfigTarget(config), spec.motors(), settings);
    SparkRetry.forDevice(SparkDevices.kind(spec.role() + FOLLOWER_ROLE, type), ids.followerId())
        .retry(APPLY_CONFIGURATION, new SparkConfigurationAttempt(spark, config));
  }

  @Override
  public void sample() {
    statorCurrentAmps = spark.getOutputCurrent();
    boolean currentOk = spark.getLastError() == REVLibError.kOk;
    temperatureCelsius = spark.getMotorTemperature();
    connected = connectedDebounce.calculate(currentOk && spark.getLastError() == REVLibError.kOk);
  }

  @Override
  public boolean connected() {
    return connected;
  }

  @Override
  public double statorCurrentAmps() {
    return statorCurrentAmps;
  }

  @Override
  public double temperatureCelsius() {
    return temperatureCelsius;
  }
}
