package org.team11785.starforge.mechanism.steptest;

import edu.wpi.first.wpilibj2.command.Subsystem;

/** A mechanism that can be stepped between two setpoints and graded. */
public interface StepTestable extends Subsystem {
  /** Commands the setpoint (height, angle or velocity in mechanism units). */
  void holdStepValue(double value);

  /** The measured value in the same units. */
  double measuredStepValue();
}
