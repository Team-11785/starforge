package org.team11785.starforge.swerve.characterization;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.tuning.SpinWheelRadius;
import org.wpilib.command2.Command;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.util.UnitConversions;

/**
 * Measures while the robot spins: adds up how far the heading turned and how far the wheels rolled.
 * When cancelled, prints the wheel radius. Does not move the robot itself.
 */
public class WheelRadiusSpinMeasurement extends Command {
  private final Drive drive;
  private double[] startWheelPositionsRadians;
  private Rotation2d lastRotation = Rotation2d.ZERO;
  private double robotTurnRadians = 0.0;

  public WheelRadiusSpinMeasurement(Drive drive) {
    this.drive = drive;
  }

  @Override
  public void initialize() {
    startWheelPositionsRadians = drive.getWheelRadiusCharacterizationPositions();
    lastRotation = drive.getRotation();
    robotTurnRadians = 0.0;
  }

  @Override
  public void execute() {
    Rotation2d rotation = drive.getRotation();
    robotTurnRadians += Math.abs(rotation.minus(lastRotation).getRadians());
    lastRotation = rotation;
  }

  @Override
  public boolean isFinished() {
    return false;
  }

  @Override
  public void end(boolean interrupted) {
    double wheelDeltaRadians =
        SpinWheelRadius.averageWheelDeltaRadians(
            startWheelPositionsRadians, drive.getWheelRadiusCharacterizationPositions());
    double wheelRadiusMeters =
        SpinWheelRadius.wheelRadiusMeters(
            robotTurnRadians, drive.getDriveBaseRadiusMeters(), wheelDeltaRadians);
    printResults(wheelDeltaRadians, wheelRadiusMeters);
  }

  private void printResults(double wheelDeltaRadians, double wheelRadiusMeters) {
    NumberFormat formatter = new DecimalFormat("#0.000");
    System.out.println("********** Wheel Radius Characterization Results **********");
    System.out.println("\tWheel Delta: " + formatter.format(wheelDeltaRadians) + " radians");
    System.out.println("\tGyro Delta: " + formatter.format(robotTurnRadians) + " radians");
    System.out.println(
        "\tWheel Radius: "
            + formatter.format(wheelRadiusMeters)
            + " meters, "
            + formatter.format(UnitConversions.metersToInches(wheelRadiusMeters))
            + " inches");
  }
}
