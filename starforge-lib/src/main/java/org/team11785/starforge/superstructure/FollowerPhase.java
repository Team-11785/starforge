package org.team11785.starforge.superstructure;

/** What the superstructure is doing. */
public enum FollowerPhase {
  /** At a node, not moving. */
  IDLE,
  /** Following an edge. */
  MOVING,
  /** Stopped part-way along an edge (disabled, timed out); waits for a request to re-plan. */
  HOLDING,
  /** Homing mechanisms; no transitions until every one is homed. */
  HOMING
}
