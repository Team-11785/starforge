package org.team11785.starforge.mechanism.sim;

/**
 * How realistic a simulated mechanism is. {@link #IDEAL} (no friction, a perfect model, booting
 * exactly where the config says) keeps the old deterministic behaviour; every option is
 * deterministic.
 *
 * @param friction Coulomb and viscous friction
 * @param mismatch how far the plant is from the controller's model
 * @param bootPositionOffset where the mechanism really is at boot minus where the config says it
 *     boots, in mechanism units; a rotor sensor still reads the configured boot position, an
 *     absolute sensor reads the truth
 * @param limitSwitches where the hardware limit switches in the config physically close
 */
public record SimPlantOptions(
    SimFriction friction,
    PlantMismatch mismatch,
    double bootPositionOffset,
    SimLimitSwitchOptions limitSwitches) {
  private static final double AT_CONFIGURED_BOOT_POSITION = 0.0;

  public static final SimPlantOptions IDEAL =
      new SimPlantOptions(SimFriction.NONE, PlantMismatch.NONE, AT_CONFIGURED_BOOT_POSITION);

  /** Options with the limit switches exactly where the config puts them. */
  public SimPlantOptions(SimFriction friction, PlantMismatch mismatch, double bootPositionOffset) {
    this(friction, mismatch, bootPositionOffset, SimLimitSwitchOptions.AT_CONFIGURED_POSITIONS);
  }

  public static SimPlantOptions withFriction(SimFriction friction) {
    return new SimPlantOptions(friction, PlantMismatch.NONE, AT_CONFIGURED_BOOT_POSITION);
  }

  public SimPlantOptions withMismatch(PlantMismatch newMismatch) {
    return new SimPlantOptions(friction, newMismatch, bootPositionOffset, limitSwitches);
  }

  public SimPlantOptions withBootPositionOffset(double offset) {
    return new SimPlantOptions(friction, mismatch, offset, limitSwitches);
  }

  public SimPlantOptions withLimitSwitches(SimLimitSwitchOptions switches) {
    return new SimPlantOptions(friction, mismatch, bootPositionOffset, switches);
  }
}
