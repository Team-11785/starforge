package org.team11785.starforge.mechanism.roller.io;

/**
 * A sensor that sees a game piece in a roller: a CANrange, a beam break on a DIO, or a simulated
 * one. The roller IO reads it inside {@code updateInputs}, so its state is logged and replays.
 *
 * <p>A LaserCAN needs GrappleLib, which Starforge does not depend on. To use one, implement this
 * interface in the robot project: build the {@code LaserCan} in the constructor, and in {@link
 * #tripped()} return whether {@code getMeasurement()} is valid and closer than your threshold.
 */
public interface PieceSensorIO {
  boolean tripped();

  boolean connected();
}
