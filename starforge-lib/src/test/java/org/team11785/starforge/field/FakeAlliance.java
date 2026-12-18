package org.team11785.starforge.field;

/** An alliance the test picks. */
public class FakeAlliance implements AllianceSource {
  private boolean red;

  public FakeAlliance(boolean red) {
    this.red = red;
  }

  public void setRed(boolean isRed) {
    red = isRed;
  }

  @Override
  public boolean isRed() {
    return red;
  }
}
