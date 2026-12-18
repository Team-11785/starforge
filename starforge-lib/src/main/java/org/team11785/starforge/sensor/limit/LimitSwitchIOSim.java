package org.team11785.starforge.sensor.limit;

import org.team11785.starforge.sensor.MechanismTruth;

/**
 * A simulated switch that closes when the mechanism's true position reaches its trigger. {@link
 * #setWireCut} shows the broken-wire behavior: a normally-closed switch then reads pressed.
 */
public class LimitSwitchIOSim implements LimitSwitchIO {
  private final MechanismTruth truth;
  private final SimSwitchTrigger trigger;
  private final boolean normallyClosed;
  private boolean wireCut = false;

  public LimitSwitchIOSim(
      MechanismTruth truth, SimSwitchPlacement placement, boolean normallyClosed) {
    this.truth = truth;
    trigger = new SimSwitchTrigger(placement);
    this.normallyClosed = normallyClosed;
  }

  public void setWireCut(boolean cut) {
    wireCut = cut;
  }

  @Override
  public void updateInputs(LimitSwitchIOInputs inputs) {
    boolean contactPressed = trigger.update(truth.position());
    inputs.dioHigh = wireCut || dioHighWhen(contactPressed);
    inputs.pressed = LimitSwitchWiring.pressed(inputs.dioHigh, normallyClosed);
  }

  private boolean dioHighWhen(boolean contactPressed) {
    return normallyClosed == contactPressed;
  }
}
