package org.team11785.starforge.swerve.characterization;

import static edu.wpi.first.units.Units.Volts;

import edu.wpi.first.units.measure.Voltage;
import java.util.function.Consumer;
import org.team11785.starforge.swerve.Drive;

/** Sends a SysId voltage to the drive motors, modules held straight. */
public class DriveCharacterizationVoltage implements Consumer<Voltage> {
  private final Drive drive;

  public DriveCharacterizationVoltage(Drive drive) {
    this.drive = drive;
  }

  @Override
  public void accept(Voltage voltage) {
    drive.runCharacterization(voltage.in(Volts));
  }
}
