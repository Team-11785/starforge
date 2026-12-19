package org.team11785.starforge.operator.io;

import org.littletonrobotics.junction.AutoLog;

/**
 * The operator's latest selection as the source reported it. {@code sequence} goes up by one for
 * every new choice, so choosing the same target twice still counts; {@code connected} is the app's
 * heartbeat (or the button box's USB connection).
 */
@AutoLog
public class OperatorSelectionIOInputs {
  public String selectedTargetId = "";
  public String pieceType = "";
  public long sequence = 0;
  public boolean connected = false;
}
