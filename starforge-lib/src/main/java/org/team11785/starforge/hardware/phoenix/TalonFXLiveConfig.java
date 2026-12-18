package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.configs.MotionMagicConfigs;
import com.ctre.phoenix6.configs.SlotConfigs;
import com.ctre.phoenix6.configs.TalonFXConfigurator;
import com.ctre.phoenix6.signals.GravityTypeValue;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.MotionConstraints;

/**
 * Changes a running Talon FX's gains and Motion Magic constraints without allocating: the config
 * objects are reused, and each change is sent without waiting for the Talon to answer, so it never
 * blocks the robot loop. Only call it when a value changed, not every loop.
 */
public class TalonFXLiveConfig {
  private static final double DO_NOT_WAIT_SECONDS = 0.0;
  private static final int SLOT_COUNT = 3;

  private final TalonFXConfigurator configurator;
  private final MechanismUnits units;
  private final GravityTypeValue gravityType;
  private final SlotConfigs[] slots = new SlotConfigs[SLOT_COUNT];
  private final MotionMagicConfigs motionMagic = new MotionMagicConfigs();

  public TalonFXLiveConfig(
      TalonFXConfigurator configurator, MechanismUnits units, GravityTypeValue gravityType) {
    this.configurator = configurator;
    this.units = units;
    this.gravityType = gravityType;
    for (int slot = 0; slot < SLOT_COUNT; slot++) {
      slots[slot] = new SlotConfigs();
      slots[slot].SlotNumber = slot;
    }
  }

  public void useGains(int slot, MechanismGains gains) {
    TalonFXConfigFactory.fillSlot(slots[slot], units, gains, gravityType);
    configurator.apply(slots[slot], DO_NOT_WAIT_SECONDS);
  }

  /** New cruise velocity, acceleration and jerk; Expo kV and kA come from {@code expoGains}. */
  public void useMotion(MotionConstraints constraints, MechanismGains expoGains) {
    TalonFXConfigFactory.fillMotionMagic(motionMagic, units, expoGains, constraints);
    configurator.apply(motionMagic, DO_NOT_WAIT_SECONDS);
  }
}
