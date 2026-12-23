package org.team11785.starforge.swerve.characterization;

import static org.wpilib.units.Units.Volts;

import java.util.function.Consumer;
import org.team11785.starforge.swerve.Drive;
import org.wpilib.units.measure.Voltage;

/** Sends a SysId voltage to the steer motors, drive motors held at zero. */
public class SteerCharacterizationVoltage implements Consumer<Voltage> {
  private final Drive drive;

  public SteerCharacterizationVoltage(Drive drive) {
    this.drive = drive;
  }

  @Override
  public void accept(Voltage voltage) {
    drive.runSteerCharacterization(voltage.in(Volts));
  }
}
