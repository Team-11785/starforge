package org.team11785.starforge.opmode;

/** Where the robot lists the OpModes a drive team can pick, and which one they picked. */
public interface OpModeRegistry {
  /** The selected id when nothing is picked. */
  long NONE = 0L;

  /**
   * Lists an OpMode.
   *
   * @param group the heading it is shown under; empty for none
   * @return the id {@link #selectedId} gives when it is picked
   */
  long add(String name, String group);

  long selectedId();
}
