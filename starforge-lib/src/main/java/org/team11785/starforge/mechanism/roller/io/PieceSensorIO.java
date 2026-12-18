package org.team11785.starforge.mechanism.roller.io;

/**
 * A sensor that sees a game piece in a roller: a CANrange, a beam break on a DIO, any distance
 * sensor ({@link DistancePieceSensor}) or a simulated one. The roller IO calls {@link
 * #updateInputs} exactly once per loop inside its own {@code updateInputs}, so the state is logged
 * and replays, and a device that measures once per loop (LaserCAN) reads it once.
 *
 * <p>Implement {@link #updateInputs}. The two-call {@link #tripped()}/{@link #connected()} form is
 * kept only as an adapter for older implementations: an implementation must override one form or
 * the other, never neither.
 *
 * <p>A LaserCAN needs GrappleLib, which Starforge does not depend on. Implement {@code
 * DistanceSensorIO} in the robot project (see {@code DistanceSensorIOLaserCan}) and wrap it in a
 * {@link DistancePieceSensor}.
 */
public interface PieceSensorIO {
  /** Reads the sensor once; the default adapts an implementation of the deprecated methods. */
  default void updateInputs(PieceSensorIOInputs inputs) {
    inputs.tripped = tripped();
    inputs.connected = connected();
  }

  /**
   * @deprecated read {@link #updateInputs} once per loop instead; this default allocates and reads
   *     the sensor again
   */
  @Deprecated
  default boolean tripped() {
    PieceSensorIOInputs inputs = new PieceSensorIOInputs();
    updateInputs(inputs);
    return inputs.tripped;
  }

  /**
   * @deprecated read {@link #updateInputs} once per loop instead; this default allocates and reads
   *     the sensor again
   */
  @Deprecated
  default boolean connected() {
    PieceSensorIOInputs inputs = new PieceSensorIOInputs();
    updateInputs(inputs);
    return inputs.connected;
  }
}
