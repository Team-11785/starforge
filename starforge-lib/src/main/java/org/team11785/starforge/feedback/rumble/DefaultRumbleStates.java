package org.team11785.starforge.feedback.rumble;

/** "Piece acquired" (a short double pulse) and "aligned" (steady while aligned). */
public final class DefaultRumbleStates {
  public static final int PIECE_ACQUIRED_PRIORITY = 20;
  public static final int ALIGNED_PRIORITY = 10;

  private static final double PULSE_STRENGTH = 1.0;
  private static final double PULSE_ON_SECONDS = 0.12;
  private static final double PULSE_OFF_SECONDS = 0.08;
  private static final int PULSE_COUNT = 2;
  private static final double ALIGNED_STRENGTH = 0.4;

  private final RumbleState pieceAcquired =
      new RumbleState(
          "PieceAcquired",
          PIECE_ACQUIRED_PRIORITY,
          new PulseRumble(PULSE_STRENGTH, PULSE_ON_SECONDS, PULSE_OFF_SECONDS, PULSE_COUNT));
  private final RumbleState aligned =
      new RumbleState("Aligned", ALIGNED_PRIORITY, new SteadyRumble(ALIGNED_STRENGTH));

  public RumbleState pieceAcquired() {
    return pieceAcquired;
  }

  public RumbleState aligned() {
    return aligned;
  }
}
