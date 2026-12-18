package org.team11785.starforge.swerve.tuning;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import java.util.Locale;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.diagnostics.MicrosecondClock;
import org.team11785.starforge.diagnostics.ReplayedClock;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.tuning.StepResponse;
import org.team11785.starforge.tuning.StepResponseTracker;

/**
 * Commands every module from one angle to another and measures each module's response, using the
 * high-rate odometry samples (250 Hz on the robot) rather than the 50 Hz loop. Logs setpoint vs
 * actual every loop and a PASS/FAIL per module at the end. The step starts at the injected clock's
 * time ({@link ReplayedClock} by default: the loop's FPGA time, the same time base as the odometry
 * samples), so replay grades the same samples.
 */
public class SteerStep extends Command {
  private static final String REPORT_FORMAT =
      "Steer step module %d: settle %.3f s, overshoot %.3f deg -> %s";
  private static final String LOG_PREFIX = "Tuning/SteerStep/";
  private static final double TOLERANCE_DEGREES = 2.0;
  private static final double MAX_SETTLE_SECONDS = 0.120;
  private static final double MAX_OVERSHOOT_DEGREES = 2.0;

  private final Drive drive;
  private final Rotation2d fromAngle;
  private final Rotation2d toAngle;
  private final double measureSeconds;
  private final MicrosecondClock clock;
  private final Timer timer = new Timer();
  private StepResponseTracker[] trackers = new StepResponseTracker[] {};
  private double stepTimestampSeconds = 0.0;

  public SteerStep(Drive drive, Rotation2d fromAngle, Rotation2d toAngle, double measureSeconds) {
    this(drive, fromAngle, toAngle, measureSeconds, new ReplayedClock());
  }

  public SteerStep(
      Drive drive,
      Rotation2d fromAngle,
      Rotation2d toAngle,
      double measureSeconds,
      MicrosecondClock clock) {
    this.clock = clock;
    this.drive = drive;
    this.fromAngle = fromAngle;
    this.toAngle = toAngle;
    this.measureSeconds = measureSeconds;
    addRequirements(drive);
  }

  @Override
  public void initialize() {
    trackers = new StepResponseTracker[drive.getModuleCount()];
    for (int i = 0; i < trackers.length; i++) {
      trackers[i] =
          new StepResponseTracker(fromAngle.getDegrees(), toAngle.getDegrees(), TOLERANCE_DEGREES);
    }
    stepTimestampSeconds = clock.nowSeconds();
    timer.restart();
  }

  @Override
  public void execute() {
    drive.pointModules(toAngle);
    double[] sampleTimestamps = drive.getOdometrySampleTimestamps();
    for (int sample = 0; sample < sampleTimestamps.length; sample++) {
      addSample(sample, sampleTimestamps[sample] - stepTimestampSeconds);
    }
    logSetpointAndActual();
  }

  @Override
  public boolean isFinished() {
    return timer.hasElapsed(measureSeconds);
  }

  @Override
  public void end(boolean interrupted) {
    for (int i = 0; i < trackers.length; i++) {
      logResult(i, trackers[i].response());
    }
  }

  private void addSample(int sample, double secondsSinceStep) {
    if (secondsSinceStep < 0.0) {
      return;
    }
    for (int i = 0; i < trackers.length; i++) {
      trackers[i].addSample(secondsSinceStep, drive.getModuleAngleAtSample(i, sample).getDegrees());
    }
  }

  private void logSetpointAndActual() {
    Logger.recordOutput(LOG_PREFIX + "SetpointDegrees", toAngle.getDegrees());
    double[] sampleTimestamps = drive.getOdometrySampleTimestamps();
    if (sampleTimestamps.length == 0) {
      return;
    }
    int latestSample = sampleTimestamps.length - 1;
    for (int i = 0; i < trackers.length; i++) {
      Logger.recordOutput(
          modulePrefix(i) + "ActualDegrees",
          drive.getModuleAngleAtSample(i, latestSample).getDegrees());
    }
  }

  private void logResult(int moduleIndex, StepResponse result) {
    String prefix = modulePrefix(moduleIndex);
    boolean passed = result.passes(MAX_SETTLE_SECONDS, MAX_OVERSHOOT_DEGREES);
    Logger.recordOutput(prefix + "ReachSeconds", result.reachSeconds());
    Logger.recordOutput(prefix + "SettleSeconds", result.settleSeconds());
    Logger.recordOutput(prefix + "OvershootDegrees", result.overshoot());
    Logger.recordOutput(prefix + "Pass", passed);
    System.out.println(
        String.format(
            Locale.ROOT,
            REPORT_FORMAT,
            moduleIndex,
            result.settleSeconds(),
            result.overshoot(),
            passed ? "PASS" : "FAIL"));
  }

  private static String modulePrefix(int moduleIndex) {
    return LOG_PREFIX + "Module" + moduleIndex + "/";
  }
}
