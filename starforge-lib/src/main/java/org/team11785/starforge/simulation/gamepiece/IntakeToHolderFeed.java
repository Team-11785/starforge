package org.team11785.starforge.simulation.gamepiece;

/**
 * Moves pieces from an {@link IntakeZone} into a {@link PieceHolder}: when the holder has room and
 * no piece is on its way, the next piece leaves the zone and travels to the holder at the feed
 * rollers' surface speed. The robot decides each loop whether the intake collects and how fast the
 * feed runs, from its own mechanisms.
 */
public class IntakeToHolderFeed {
  private final IntakeZone zone;
  private final PieceTravel travel;
  private final PieceHolder holder;

  public IntakeToHolderFeed(IntakeZone zone, PieceTravel travel, PieceHolder holder) {
    this.zone = zone;
    this.travel = travel;
    this.holder = holder;
  }

  /**
   * @param collecting whether the intake is down and spinning this loop
   * @param feedSurfaceSpeedMetersPerSec the speed pushing pieces toward the holder; zero or less
   *     leaves a travelling piece where it is
   */
  public void update(boolean collecting, double feedSurfaceSpeedMetersPerSec, double loopSeconds) {
    zone.run(collecting);
    startNextPiece(feedSurfaceSpeedMetersPerSec);
    if (travel.advance(feedSurfaceSpeedMetersPerSec, loopSeconds)) {
      holder.add();
    }
  }

  /** Whether a piece is between the intake and the holder. */
  public boolean isPieceTravelling() {
    return travel.isMoving();
  }

  private void startNextPiece(double feedSurfaceSpeedMetersPerSec) {
    boolean feedRunning = feedSurfaceSpeedMetersPerSec > 0.0;
    if (feedRunning && !travel.isMoving() && holder.hasRoom() && zone.takePiece()) {
      travel.start();
    }
  }
}
