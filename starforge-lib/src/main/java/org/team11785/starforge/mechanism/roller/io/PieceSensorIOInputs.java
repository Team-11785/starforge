package org.team11785.starforge.mechanism.roller.io;

import org.littletonrobotics.junction.AutoLog;

/** What a piece sensor reports each loop, read in one call. */
@AutoLog
public class PieceSensorIOInputs {
  public boolean tripped = false;
  public boolean connected = false;
}
