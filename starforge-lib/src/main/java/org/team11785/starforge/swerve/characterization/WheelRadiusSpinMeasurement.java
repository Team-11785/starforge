package org.team11785.starforge.swerve.characterization;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.tuning.SpinWheelRadius;
import org.team11785.starforge.tuning.TurnCounter;
import org.wpilib.command2.Command;
import org.wpilib.math.util.UnitConversions;

/**
 * Measures while the robot spins: adds up how far the heading turned and how far the wheels rolled.
 * When cancelled, prints the wheel radius. Does not move the robot itself.
 */
public class WheelRadiusSpinMeasurement extends Command {
  private final Drive drive;
  private double[] startWheelPositionsRadians;
  private final TurnCounter turnCounter = new TurnCounter();

  public WheelRadiusSpinMeasurement(Drive drive) {
    this.drive = drive;
  }

  @Override
  public void initialize() {
    startWheelPositionsRadians = drive.getWheelRadiusCharacterizationPositions();
    turnCounter.reset(drive.getRawHeading().getDegrees());
  }

  @Override
  public void execute() {
    turnCounter.update(drive.getRawHeading().getDegrees());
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
    double robotTurnRadians =
        UnitConversions.degreesToRadians(Math.abs(turnCounter.totalDegrees()));
    double wheelRadiusMeters =
        SpinWheelRadius.wheelRadiusMeters(
            robotTurnRadians, drive.getDriveBaseRadiusMeters(), wheelDeltaRadians);
    printResults(wheelDeltaRadians, robotTurnRadians, wheelRadiusMeters);
  }

  private void printResults(
      double wheelDeltaRadians, double robotTurnRadians, double wheelRadiusMeters) {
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
