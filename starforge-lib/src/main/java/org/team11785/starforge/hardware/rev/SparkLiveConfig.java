package org.team11785.starforge.hardware.rev;

import com.revrobotics.spark.config.SparkBaseConfig;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;

/**
 * Changes a running Spark's gains and MAXMotion constraints without waiting for an answer, like
 * {@code TalonFXLiveConfig}. REVLib configs cannot be cleared and reused, so each change builds a
 * small new one: call it only when a value changed, never every loop.
 */
public class SparkLiveConfig {
  private final SparkMotorGroup motors;
  private final SparkControllerType type;
  private final SparkUnits units;
  private final SparkGravityType gravity;
  private final SparkFeedforwardPlacement placement;

  public SparkLiveConfig(
      SparkMotorGroup motors,
      SparkControllerType type,
      SparkUnits units,
      SparkGravityType gravity,
      SparkFeedforwardPlacement placement) {
    this.motors = motors;
    this.type = type;
    this.units = units;
    this.gravity = gravity;
    this.placement = placement;
  }

  public void useGains(int slot, MechanismGains gains) {
    SparkBaseConfig partial = SparkDevices.newConfig(type);
    SparkConfigFactory.fillSlot(
        new SparkBaseConfigTarget(partial), slot, units, placement.gainsOnSpark(gains), gravity);
    motors.configureLive(partial);
  }

  /** New MAXMotion cruise velocity and acceleration for the first {@code slotCount} slots. */
  public void useMotion(MotionConstraints constraints, int slotCount) {
    SparkBaseConfig partial = SparkDevices.newConfig(type);
    SparkConfigFactory.maxMotion(new SparkBaseConfigTarget(partial), constraints, slotCount);
    motors.configureLive(partial);
  }
}
