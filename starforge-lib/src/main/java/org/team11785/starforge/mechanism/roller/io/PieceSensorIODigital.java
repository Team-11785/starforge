package org.team11785.starforge.mechanism.roller.io;

import org.wpilib.hardware.discrete.DigitalInput;

/** A beam break or limit switch on a Systemcore DIO port. */
public class PieceSensorIODigital implements PieceSensorIO {
  private final DigitalInput input;
  private final boolean trippedWhenLow;

  /**
   * @param channel the DIO port
   * @param trippedWhenLow true for a beam break that pulls the line low when the beam is broken
   */
  public PieceSensorIODigital(int channel, boolean trippedWhenLow) {
    input = new DigitalInput(channel);
    this.trippedWhenLow = trippedWhenLow;
  }

  @Override
  public void updateInputs(PieceSensorIOInputs inputs) {
    inputs.tripped = input.get() != trippedWhenLow;
    inputs.connected = true;
  }
}
