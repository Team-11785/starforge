package org.team11785.starforge.swerve.characterization;

import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.tuning.FeedforwardFit;
import org.team11785.starforge.tuning.FeedforwardGains;

/**
 * Ramps the drive voltage up slowly and records velocity against voltage. When cancelled, fits and
 * prints kS and kV.
 */
public class FeedforwardRamp extends Command {
  private static final double RAMP_VOLTS_PER_SEC = 0.1;

  private final Drive drive;
  private final List<Double> velocitySamples = new ArrayList<>();
  private final List<Double> voltageSamples = new ArrayList<>();
  private final Timer timer = new Timer();

  public FeedforwardRamp(Drive drive) {
    this.drive = drive;
    addRequirements(drive);
  }

  @Override
  public void initialize() {
    velocitySamples.clear();
    voltageSamples.clear();
    timer.restart();
  }

  @Override
  public void execute() {
    double volts = timer.get() * RAMP_VOLTS_PER_SEC;
    drive.runCharacterization(volts);
    velocitySamples.add(drive.getFFCharacterizationVelocity());
    voltageSamples.add(volts);
  }

  @Override
  public boolean isFinished() {
    return false;
  }

  @Override
  public void end(boolean interrupted) {
    printGains(FeedforwardFit.fit(velocitySamples, voltageSamples));
  }

  private static void printGains(FeedforwardGains gains) {
    NumberFormat formatter = new DecimalFormat("#0.00000");
    System.out.println("********** Drive FF Characterization Results **********");
    System.out.println("\tkS: " + formatter.format(gains.kS()));
    System.out.println("\tkV: " + formatter.format(gains.kV()));
  }
}
