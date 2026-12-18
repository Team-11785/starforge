package org.team11785.starforge.swerve.tuner;

import edu.wpi.first.wpilibj.Alert;
import edu.wpi.first.wpilibj.Alert.AlertType;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.swerve.sim.DriveMotorModel;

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

  /** Logs the expected and configured gains, prints them, and warns when kS is missing. */
  public void report() {
    logGains();
    printGains();
    if (isFrictionMissingFromGains()) {
      warnMissingKs();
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

  private void warnMissingKs() {
    new Alert(String.format(MISSING_KS_TEXT, simFrictionVolts), AlertType.kWarning).set(true);
  }
}
