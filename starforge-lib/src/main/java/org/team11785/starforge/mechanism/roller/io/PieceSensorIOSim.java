package org.team11785.starforge.mechanism.roller.io;

import org.team11785.starforge.simulation.gamepiece.HeldPieceSensor;

/**
 * A simulated piece sensor. It reads a source each loop: the game-piece simulation's {@code
 * PieceHolder}, a {@code SimDistancePieceSight} over a simulated distance, or (built with no
 * source) a value set by hand with {@link #setTripped}.
 */
public class PieceSensorIOSim implements PieceSensorIO {
  private final SettablePieceSight manual = new SettablePieceSight();
  private final HeldPieceSensor source;

  /** A sensor set by hand with {@link #setTripped}. */
  public PieceSensorIOSim() {
    source = manual;
  }

  /** A sensor that sees whatever the source holds; {@link #setTripped} then does nothing. */
  public PieceSensorIOSim(HeldPieceSensor source) {
    this.source = source;
  }

  public void setTripped(boolean pieceSeen) {
    manual.set(pieceSeen);
  }

  @Override
  public void updateInputs(PieceSensorIOInputs inputs) {
    inputs.tripped = source.isPieceHeld();
    inputs.connected = true;
  }
}
