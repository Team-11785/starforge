package org.team11785.starforge.vision;

/** A clock the test sets by hand. */
public class FakeVisionClock implements VisionClock {
  private double nowSeconds;

  public FakeVisionClock(double nowSeconds) {
    this.nowSeconds = nowSeconds;
  }

  public void set(double seconds) {
    nowSeconds = seconds;
  }

  @Override
  public double nowSeconds() {
    return nowSeconds;
  }
}
