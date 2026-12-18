package org.team11785.starforge.sensor.limit;

/** A switch that closes at its trigger position and opens again past the hysteresis. */
public class SimSwitchTrigger {
  private final SimSwitchPlacement placement;
  private final double direction;
  private boolean pressed = false;

  public SimSwitchTrigger(SimSwitchPlacement placement) {
    this.placement = placement;
    direction = placement.side() == SwitchSide.ABOVE ? 1.0 : -1.0;
  }

  /** Adds one position; returns whether the switch is pressed. */
  public boolean update(double position) {
    double pastTrigger = direction * (position - placement.triggerPosition());
    pressed = pressed ? pastTrigger >= -placement.hysteresis() : pastTrigger >= 0.0;
    return pressed;
  }

  public boolean pressed() {
    return pressed;
  }
}
