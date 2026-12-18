package org.team11785.starforge.mechanism.roller;

import org.team11785.starforge.mechanism.roller.io.RollerIOInputs;

/** A beam break, CANrange or LaserCAN reported through the roller's IO. */
public class SensorPieceDetector implements PieceDetector {
  @Override
  public boolean detect(RollerIOInputs inputs) {
    return inputs.pieceSensorTripped;
  }
}
