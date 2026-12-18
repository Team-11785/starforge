package org.team11785.starforge.vision.trust;

/** Which parts of a vision pose the estimator may use. */
public interface MeasurementUse {
  void restrict(VisionStdDevs stdDevs);
}
