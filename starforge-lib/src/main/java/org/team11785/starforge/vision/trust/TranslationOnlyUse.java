package org.team11785.starforge.vision.trust;

/** Only x and y count; the gyro keeps the heading. */
public class TranslationOnlyUse implements MeasurementUse {
  @Override
  public void restrict(VisionStdDevs stdDevs) {
    stdDevs.ignoreHeading();
  }
}
