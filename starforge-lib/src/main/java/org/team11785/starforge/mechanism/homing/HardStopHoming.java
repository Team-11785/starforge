package org.team11785.starforge.mechanism.homing;

/** The homing procedure: drive into the stop, wait for a steady stall, zero there. */
public class HardStopHoming implements HomingProcedure {
  private final HomingTarget target;
  private final HomingSettings settings;
  private final StallDetector stall;
  private boolean stalled = false;

  public HardStopHoming(HomingTarget target, HomingSettings settings) {
    this.target = target;
    this.settings = settings;
    stall = new StallDetector(settings.stallAmps(), settings.stallSpeed(), settings.stallLoops());
  }

  @Override
  public void start() {
    stall.reset();
    stalled = false;
    target.runHomingVoltage(settings.volts());
  }

  /** Call once per loop after the mechanism's inputs are fresh; true once it is at the stop. */
  @Override
  public boolean update() {
    stalled = stall.update(target.statorCurrentAmps(), target.homingSpeed());
    return stalled;
  }

  /** Zeroes at the stop when it got there; otherwise just stops the mechanism. */
  @Override
  public void finish() {
    if (stalled) {
      target.finishHoming(settings.stopPosition());
    } else {
      target.stop();
    }
  }
}
