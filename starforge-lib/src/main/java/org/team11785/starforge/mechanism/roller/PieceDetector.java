package org.team11785.starforge.mechanism.roller;

import org.team11785.starforge.mechanism.roller.io.RollerIOInputs;

/** Decides whether a roller holds a game piece. Called once per loop with fresh inputs. */
public interface PieceDetector {
  boolean detect(RollerIOInputs inputs);
}
