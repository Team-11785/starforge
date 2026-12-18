package org.team11785.starforge.mechanism.command;

import edu.wpi.first.wpilibj.Alert;
import edu.wpi.first.wpilibj.Alert.AlertType;
import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.diagnostics.MicrosecondClock;
import org.team11785.starforge.diagnostics.ReplayedClock;
import org.team11785.starforge.mechanism.homing.Homeable;
import org.team11785.starforge.mechanism.homing.HomingProgress;
import org.team11785.starforge.mechanism.homing.HomingSettings;
import org.team11785.starforge.mechanism.homing.TimedHoming;

/**
 * Homes an elevator or pivot: drives slowly into its hard stop with the soft limits ignored until
 * it stalls for the set number of loops, then zeroes there and holds. Interrupted, it only stops.
 * With a timeout it gives up after that many seconds, stops, and raises an error {@link Alert} that
 * stays up until a later run reaches the stop. Time comes from the injected clock, {@link
 * ReplayedClock} by default, so replay reproduces a timeout.
 */
public class HomeToHardStop extends Command {
  private static final double NO_TIMEOUT = Double.POSITIVE_INFINITY;
  private static final String TIMEOUT_TEXT_FORMAT = "%s: homing timed out after %.1f s";

  private final TimedHoming homing;
  private final Alert timeoutAlert;
  private final MicrosecondClock clock;
  private HomingProgress progress = HomingProgress.RUNNING;

  public HomeToHardStop(Homeable mechanism, HomingSettings settings) {
    this(mechanism, settings, NO_TIMEOUT);
  }

  public HomeToHardStop(Homeable mechanism, HomingSettings settings, double timeoutSeconds) {
    this(mechanism, settings, timeoutSeconds, new ReplayedClock());
  }

  public HomeToHardStop(
      Homeable mechanism, HomingSettings settings, double timeoutSeconds, MicrosecondClock clock) {
    this.clock = clock;
    homing = new TimedHoming(mechanism, settings, timeoutSeconds);
    timeoutAlert =
        new Alert(
            String.format(TIMEOUT_TEXT_FORMAT, mechanism.getName(), timeoutSeconds),
            AlertType.kError);
    addRequirements(mechanism);
  }

  @Override
  public void initialize() {
    progress = HomingProgress.RUNNING;
    homing.start(clock.nowSeconds());
  }

  @Override
  public void execute() {
    progress = homing.update(clock.nowSeconds());
  }

  @Override
  public boolean isFinished() {
    return progress != HomingProgress.RUNNING;
  }

  @Override
  public void end(boolean interrupted) {
    homing.finish();
    showTimeoutUnlessInterrupted();
  }

  private void showTimeoutUnlessInterrupted() {
    if (progress != HomingProgress.RUNNING) {
      timeoutAlert.set(progress == HomingProgress.TIMED_OUT);
    }
  }
}
