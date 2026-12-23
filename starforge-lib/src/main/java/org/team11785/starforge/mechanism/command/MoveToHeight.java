package org.team11785.starforge.mechanism.command;

import org.team11785.starforge.mechanism.elevator.Elevator;
import org.wpilib.command2.Command;

/** Moves the elevator to a height and finishes there; the elevator keeps holding it. */
public class MoveToHeight extends Command {
  private final Elevator elevator;
  private final double heightMeters;

  public MoveToHeight(Elevator elevator, double heightMeters) {
    this.elevator = elevator;
    this.heightMeters = heightMeters;
    addRequirements(elevator);
  }

  @Override
  public void initialize() {
    elevator.setGoalHeight(heightMeters);
  }

  @Override
  public boolean isFinished() {
    return elevator.atGoal();
  }
}
