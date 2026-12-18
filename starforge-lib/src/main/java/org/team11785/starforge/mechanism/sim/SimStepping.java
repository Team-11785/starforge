package org.team11785.starforge.mechanism.sim;

/**
 * How finely a robot loop is split for the simulated motor controller, which runs its closed loop
 * far faster than the robot loop (a Talon FX runs at 1 kHz).
 */
public record SimStepping(double loopPeriodSeconds, int stepsPerLoop) {
  public static final double DEFAULT_LOOP_PERIOD_SECONDS = 0.02;
  public static final int DEFAULT_STEPS_PER_LOOP = 20;

  public static SimStepping talonRate() {
    return new SimStepping(DEFAULT_LOOP_PERIOD_SECONDS, DEFAULT_STEPS_PER_LOOP);
  }

  public double stepSeconds() {
    return loopPeriodSeconds / stepsPerLoop;
  }
}
