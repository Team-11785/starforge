package org.team11785.starforge.swerve.sim;

import static org.wpilib.units.Units.Seconds;

import org.ironmaple.simulation.SimulatedArena;
import org.wpilib.framework.TimedRobot;
import org.wpilib.system.Timer;

/**
 * Timestamps for the odometry samples maple-sim caches once per physics sub-tick, spread over the
 * last robot loop the way the real odometry thread spreads its samples.
 */
public final class SimOdometryTimestamps {
  private SimOdometryTimestamps() {}

  public static double[] forLastLoop() {
    int sampleCount = SimulatedArena.getSimulationSubTicksIn1Period();
    double subTickSeconds = SimulatedArena.getSimulationDt().in(Seconds);
    double loopStartSeconds = Timer.getTimestamp() - TimedRobot.DEFAULT_PERIOD;
    double[] timestamps = new double[sampleCount];
    for (int i = 0; i < sampleCount; i++) {
      timestamps[i] = loopStartSeconds + (i + 1) * subTickSeconds;
    }
    return timestamps;
  }
}
