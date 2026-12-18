package org.team11785.starforge.sensor;

/** A boolean that changes only after the raw value has held the new state for several loops. */
public class LoopDebouncer {
  private final int loopsRequired;
  private boolean state;
  private int loopsDisagreeing = 0;

  /**
   * @param loopsRequired loops in a row; 0 or 1 passes every change through at once
   */
  public LoopDebouncer(int loopsRequired, boolean initialState) {
    this.loopsRequired = loopsRequired;
    state = initialState;
  }

  public boolean update(boolean raw) {
    loopsDisagreeing = raw == state ? 0 : loopsDisagreeing + 1;
    if (loopsDisagreeing >= loopsRequired) {
      state = raw;
      loopsDisagreeing = 0;
    }
    return state;
  }
}
