package org.team11785.starforge.mechanism.voltagetest;

/**
 * One push in one direction, ended before the mechanism reaches the end of its travel. Plain logic:
 * the caller passes the time, so it runs without a robot.
 */
public class VoltagePass {
  private final VoltageTestTarget target;
  private final VoltageShape shape;
  private final TestDirection direction;
  private final VoltageTestSettings settings;

  public VoltagePass(
      VoltageTestTarget target,
      VoltageShape shape,
      TestDirection direction,
      VoltageTestSettings settings) {
    this.target = target;
    this.shape = shape;
    this.direction = direction;
    this.settings = settings;
  }

  /** The name logged while it runs, such as {@code RampForward}. */
  public String name() {
    return shape.name() + (direction == TestDirection.FORWARD ? "Forward" : "Reverse");
  }

  /** Call once per loop until {@link #isFinished}. */
  public void push(double seconds) {
    target.runVoltage(direction.signed(shape.voltsAt(seconds)));
  }

  public boolean isFinished(double seconds) {
    return seconds >= settings.maxPassSeconds() || isRunningOutOfTravel();
  }

  /** Only looks ahead: an elevator may sag onto its lower end before a ramp lifts it. */
  private boolean isRunningOutOfTravel() {
    double coast =
        Math.max(0.0, direction.signed(target.testVelocity())) * settings.brakingSeconds();
    double room = direction.roomLeft(target.testTravel(), target.testPosition());
    return room - coast <= settings.endMargin();
  }
}
