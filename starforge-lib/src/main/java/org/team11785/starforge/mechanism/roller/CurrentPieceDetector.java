package org.team11785.starforge.mechanism.roller;

import org.team11785.starforge.mechanism.roller.io.RollerIOInputs;

/**
 * A piece is held once the stator current has stayed above a threshold for several loops in a row,
 * which filters out the spike when the motor starts.
 */
public class CurrentPieceDetector implements PieceDetector {
  private final double thresholdAmps;
  private final int loopsRequired;
  private int loopsAbove = 0;

  public CurrentPieceDetector(double thresholdAmps, int loopsRequired) {
    this.thresholdAmps = thresholdAmps;
    this.loopsRequired = loopsRequired;
  }

  @Override
  public boolean detect(RollerIOInputs inputs) {
    loopsAbove = inputs.statorCurrentAmps > thresholdAmps ? loopsAbove + 1 : 0;
    return loopsAbove >= loopsRequired;
  }
}
