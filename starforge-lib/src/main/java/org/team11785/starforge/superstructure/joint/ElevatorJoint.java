package org.team11785.starforge.superstructure.joint;

import org.team11785.starforge.mechanism.elevator.Elevator;
import org.team11785.starforge.superstructure.SuperstructureJoint;

/** An {@link Elevator} as a superstructure joint; goals are heights in meters. */
public class ElevatorJoint implements SuperstructureJoint {
  private final Elevator elevator;

  public ElevatorJoint(Elevator elevator) {
    this.elevator = elevator;
  }

  @Override
  public String name() {
    return elevator.getName();
  }

  @Override
  public void setGoal(double heightMeters) {
    elevator.setGoalHeight(heightMeters);
  }

  @Override
  public boolean atGoal() {
    return elevator.atGoal();
  }

  @Override
  public double position() {
    return elevator.heightMeters();
  }

  @Override
  public double goal() {
    return elevator.goalMeters();
  }

  @Override
  public void hold() {
    elevator.setGoalHeight(elevator.heightMeters());
  }
}
