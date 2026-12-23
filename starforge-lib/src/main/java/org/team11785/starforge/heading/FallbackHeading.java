package org.team11785.starforge.heading;

import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Twist2d;

/**
 * Uses the primary source while it is connected and the backup otherwise. Both are updated every
 * sample, and switching re-seeds the new source so the heading never jumps.
 *
 * <p>The first sample picks the source without re-seeding: the output starts as that source's raw
 * heading, so a robot whose primary is connected at boot reports the primary's own heading.
 */
public class FallbackHeading implements HeadingSource {
  private final HeadingSource primary;
  private final HeadingSource backup;
  private boolean usingPrimary = false;
  private boolean sourceChosen = false;
  private Rotation2d offset = Rotation2d.ZERO;
  private Rotation2d lastHeading = Rotation2d.ZERO;

  public FallbackHeading(HeadingSource primary, HeadingSource backup) {
    this.primary = primary;
    this.backup = backup;
  }

  @Override
  public void periodic() {
    primary.periodic();
    backup.periodic();
  }

  @Override
  public Rotation2d headingAt(int sampleIndex, Twist2d wheelTwist) {
    Rotation2d primaryHeading = primary.headingAt(sampleIndex, wheelTwist);
    Rotation2d backupHeading = backup.headingAt(sampleIndex, wheelTwist);
    boolean primaryConnected = primary.isConnected();
    Rotation2d activeHeading = primaryConnected ? primaryHeading : backupHeading;

    if (!sourceChosen) {
      chooseFirstSource(primaryConnected);
    } else if (primaryConnected != usingPrimary) {
      switchSource(primaryConnected, activeHeading);
    }
    lastHeading = activeHeading.plus(offset);
    return lastHeading;
  }

  @Override
  public HeadingDrift drift() {
    return usingPrimary ? primary.drift() : backup.drift();
  }

  private void chooseFirstSource(boolean primaryConnected) {
    usingPrimary = primaryConnected;
    sourceChosen = true;
  }

  private void switchSource(boolean primaryConnected, Rotation2d activeHeading) {
    offset = lastHeading.minus(activeHeading);
    usingPrimary = primaryConnected;
  }

  /** True while the primary source is the one being used. */
  public boolean isUsingPrimary() {
    return usingPrimary;
  }
}
