package org.team11785.starforge.feedback.led;

/**
 * The default priorities, higher wins. Gaps leave room for robot states in between. Robot
 * conditions that need the pit crew (errors, brownout) beat match feedback; endgame beats mechanism
 * states so the drivers never miss the clock.
 */
public final class LedPriority {
  public static final int IDLE = 0;
  public static final int DISABLED = 10;
  public static final int ROBOT_READY = 15;
  public static final int INTAKING = 20;
  public static final int PIECE_HELD = 30;
  public static final int ALIGNED = 40;
  public static final int ENDGAME = 60;
  public static final int LOW_BATTERY = 70;
  public static final int ERROR = 80;
  public static final int BROWNOUT = 90;

  private LedPriority() {}
}
