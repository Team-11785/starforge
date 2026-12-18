package org.team11785.starforge.mechanism.roller.io;

/**
 * Decides whether a piece is there from a distance: a threshold with hysteresis, then a debounce in
 * loops. An invalid reading counts as no piece (nothing in front of the sensor).
 */
public class PieceFromDistance {
  private final DistancePieceSettings settings;
  private boolean pieceSeen = false;
  private int loopsDisagreeing = 0;

  public PieceFromDistance(DistancePieceSettings settings) {
    this.settings = settings;
  }

  /** Adds one loop's reading; returns the debounced state. */
  public boolean update(double distanceMeters, boolean valid) {
    boolean rawSeen = valid && distanceMeters < switchingDistance();
    loopsDisagreeing = rawSeen == pieceSeen ? 0 : loopsDisagreeing + 1;
    if (loopsDisagreeing >= settings.debounceLoops()) {
      pieceSeen = rawSeen;
      loopsDisagreeing = 0;
    }
    return pieceSeen;
  }

  public boolean pieceSeen() {
    return pieceSeen;
  }

  private double switchingDistance() {
    return pieceSeen
        ? settings.thresholdMeters() + settings.hysteresisMeters()
        : settings.thresholdMeters();
  }
}
