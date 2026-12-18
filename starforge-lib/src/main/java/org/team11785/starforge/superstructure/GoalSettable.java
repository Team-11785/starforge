package org.team11785.starforge.superstructure;

/** Something that can be sent to a goal in its own units (meters, radians, volts). */
public interface GoalSettable {
  void setGoal(double goal);
}
