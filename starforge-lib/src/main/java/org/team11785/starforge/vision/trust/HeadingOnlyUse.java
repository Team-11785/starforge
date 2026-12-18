package org.team11785.starforge.vision.trust;

/** Only the heading counts, for re-zeroing a drifting gyro without moving the position. */
public class HeadingOnlyUse implements MeasurementUse {
  @Override
  public void restrict(VisionStdDevs stdDevs) {
    stdDevs.ignoreTranslation();
  }
}
