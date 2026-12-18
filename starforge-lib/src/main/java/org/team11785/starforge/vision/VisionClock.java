package org.team11785.starforge.vision;

/** The current time on the same clock as the camera timestamps (FPGA seconds). */
public interface VisionClock {
  double nowSeconds();
}
