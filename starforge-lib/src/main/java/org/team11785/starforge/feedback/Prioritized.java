package org.team11785.starforge.feedback;

/** A feedback state with a name for the log and a priority: higher wins. */
public interface Prioritized {
  String name();

  int priority();
}
