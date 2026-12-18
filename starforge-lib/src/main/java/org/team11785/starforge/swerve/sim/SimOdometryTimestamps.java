package org.team11785.starforge.swerve.sim;

import static edu.wpi.first.units.Units.Seconds;

import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.Timer;
import org.ironmaple.simulation.SimulatedArena;

/**
 * Timestamps for the odometry samples maple-sim caches once per physics sub-tick, spread over the
 * last robot loop the way the real odometry thread spreads its samples.
 */
public final class SimOdometryTimestamps {
  private SimOdometryTimestamps() {}

  public static double[] forLastLoop() {
    int sampleCount = SimulatedArena.getSimulationSubTicksIn1Period();
    double subTickSeconds = SimulatedArena.getSimulationDt().in(Seconds);
    double loopStartSeconds = Timer.getFPGATimestamp() - TimedRobot.kDefaultPeriod;
    double[] timestamps = new double[sampleCount];
    for (int i = 0; i < sampleCount; i++) {
      timestamps[i] = loopStartSeconds + (i + 1) * subTickSeconds;
    }
    return timestamps;
  }
}
