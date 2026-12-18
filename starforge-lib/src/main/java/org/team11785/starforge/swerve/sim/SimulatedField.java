package org.team11785.starforge.swerve.sim;

import org.ironmaple.simulation.SimulatedArena;
import org.ironmaple.simulation.drivesims.AbstractDriveTrainSimulation;
import org.littletonrobotics.junction.Logger;

/**
 * A maple-sim field (the season's arena, passed in) with the robot's physics body on it. {@link
 * #step()} advances it by one robot loop and logs where the robot really is.
 *
 * <p>maple-sim looks its arena up through a static instance; this is the one place that sets it.
 */
public class SimulatedField {
  private static final String TRUE_POSE_KEY = "FieldSimulation/RobotPosition";

  private final SimulatedArena arena;
  private final SimulatedRobotPose truePose;

  /**
   * @param arena the season's field, for example {@code new Arena2026Rebuilt()}
   */
  public SimulatedField(SimulatedArena arena, AbstractDriveTrainSimulation drivetrain) {
    this.arena = arena;
    SimulatedArena.overrideInstance(arena);
    arena.addDriveTrainSimulation(drivetrain);
    truePose = new SimulatedRobotPose(drivetrain);
  }

  public SimulatedRobotPose truePose() {
    return truePose;
  }

  /** Runs one robot loop of physics, then logs the robot's true pose. */
  public void step() {
    arena.simulationPeriodic();
    Logger.recordOutput(TRUE_POSE_KEY, truePose.robotPose());
  }
}
