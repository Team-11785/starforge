package org.team11785.starforge.swerve.tuner;

import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.swerve.sim.DriveMotorModel;
import org.wpilib.util.Alert;
import org.wpilib.util.Alert.Level;

/**
 * Startup sanity check of the drive feedforward: the gains the Talons will run next to what the
 * motor model and the robot's mass predict, logged under {@code Drive/Model/}. A drive kS of zero
 * while the sim models drive friction raises a warning: the sim then needs volts the real gains
 * never give, and the twin check blames the wrong gain.
 */
public class DriveFeedforwardCheck {
  private static final String PREFIX = "Drive/Model/";
  private static final String MISSING_KS_TEXT =
      "Drive kS is 0 but the sim drive friction is %.2f V: measure kS or the robot will lag the"
          + " sim at low speed";
  private static final String MISSING_KA_TEXT =
      "Drive kA is 0: the robot will lag whenever it speeds up or brakes. The motor model expects"
          + " %.3f V/(rot/s^2)";
  private static final String ROTOR_UNITS_TEXT =
      "Drive kV %.3f looks like volts per motor rot/s (x gear ratio %.2f = %.3f, model %.3f):"
          + " the drive motor controller measures wheel rotations, so multiply kV, kA and kP by the ratio";

  /** How close configured kV x gear ratio must be to the model to call it rotor units. */
  private static final double ROTOR_UNITS_TOLERANCE = 0.2;

  private static final String REPORT =
      "Drive model: kV %.4f expected / %.4f configured V/(rot/s), kA %.5f expected / %.5f"
          + " configured V/(rot/s^2), kS %.3f V, sim friction %.3f V%n";

  private final double configuredKsVolts;
  private final double configuredKvVoltsPerRotPerSec;
  private final double configuredKaVoltsPerRotPerSecSq;
  private final double simFrictionVolts;
  private final DriveMotorModel model;

  /**
   * @param configuredKvVoltsPerRotPerSec the drive Slot0 kV, per wheel rotation
   * @param simFrictionVolts the drive friction voltage maple-sim and the sim drive loop use
   */
  public DriveFeedforwardCheck(
      double configuredKsVolts,
      double configuredKvVoltsPerRotPerSec,
      double configuredKaVoltsPerRotPerSecSq,
      double simFrictionVolts,
      DriveMotorModel model) {
    this.configuredKsVolts = configuredKsVolts;
    this.configuredKvVoltsPerRotPerSec = configuredKvVoltsPerRotPerSec;
    this.configuredKaVoltsPerRotPerSecSq = configuredKaVoltsPerRotPerSecSq;
    this.simFrictionVolts = simFrictionVolts;
    this.model = model;
  }

  public boolean isFrictionMissingFromGains() {
    return configuredKsVolts == 0.0 && simFrictionVolts > 0.0;
  }

  /** Without kA the acceleration the drive sends with every setpoint does nothing. */
  public boolean isAccelerationMissingFromGains() {
    return configuredKaVoltsPerRotPerSecSq == 0.0;
  }

  /**
   * True when the configured kV matches the model only after multiplying by the gear ratio: the
   * gains were written per motor rotation (Tuner X's swerve API units) but the drive Talon here
   * measures wheel rotations.
   */
  public boolean isKvInMotorRotations() {
    double expected = model.expectedKvVoltsPerRotPerSec();
    double scaledToWheel = configuredKvVoltsPerRotPerSec * model.gearRatio();
    return !isNear(configuredKvVoltsPerRotPerSec, expected) && isNear(scaledToWheel, expected);
  }

  private static boolean isNear(double value, double reference) {
    return Math.abs(value / reference - 1.0) <= ROTOR_UNITS_TOLERANCE;
  }

  /** Logs the expected and configured gains, prints them, and warns when kS or kA is missing. */
  public void report() {
    logGains();
    printGains();
    if (isFrictionMissingFromGains()) {
      warnMissingKs();
    }
    if (isAccelerationMissingFromGains()) {
      warnMissingKa();
    }
    if (isKvInMotorRotations()) {
      warnMotorRotationUnits();
    }
  }

  private void logGains() {
    Logger.recordOutput(
        PREFIX + "ExpectedKvVoltsPerRotPerSec", model.expectedKvVoltsPerRotPerSec());
    Logger.recordOutput(
        PREFIX + "ExpectedKaVoltsPerRotPerSecSq", model.expectedKaVoltsPerRotPerSecSq());
    Logger.recordOutput(
        PREFIX + "ReflectedInertiaKgMetersSquared", model.reflectedInertiaKgMetersSquared());
    Logger.recordOutput(PREFIX + "ConfiguredKsVolts", configuredKsVolts);
    Logger.recordOutput(PREFIX + "ConfiguredKvVoltsPerRotPerSec", configuredKvVoltsPerRotPerSec);
    Logger.recordOutput(
        PREFIX + "ConfiguredKaVoltsPerRotPerSecSq", configuredKaVoltsPerRotPerSecSq);
    Logger.recordOutput(PREFIX + "SimFrictionVolts", simFrictionVolts);
    Logger.recordOutput(PREFIX + "FrictionMissingFromGains", isFrictionMissingFromGains());
    Logger.recordOutput(PREFIX + "KvInMotorRotations", isKvInMotorRotations());
  }

  private void printGains() {
    System.out.printf(
        REPORT,
        model.expectedKvVoltsPerRotPerSec(),
        configuredKvVoltsPerRotPerSec,
        model.expectedKaVoltsPerRotPerSecSq(),
        configuredKaVoltsPerRotPerSecSq,
        configuredKsVolts,
        simFrictionVolts);
  }

  private void warnMotorRotationUnits() {
    double ratio = model.gearRatio();
    String text =
        String.format(
            ROTOR_UNITS_TEXT,
            configuredKvVoltsPerRotPerSec,
            ratio,
            configuredKvVoltsPerRotPerSec * ratio,
            model.expectedKvVoltsPerRotPerSec());
    new Alert(text, Level.MEDIUM).set(true);
  }

  private void warnMissingKa() {
    new Alert(String.format(MISSING_KA_TEXT, model.expectedKaVoltsPerRotPerSecSq()), Level.MEDIUM)
        .set(true);
  }

  private void warnMissingKs() {
    new Alert(String.format(MISSING_KS_TEXT, simFrictionVolts), Level.MEDIUM).set(true);
  }
}
