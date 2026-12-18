package org.team11785.starforge.superstructure;

/** Where the superstructure reports faults the drive team must see. */
public interface SuperstructureAlarms {
  void edgeTimedOut(String text);

  void edgeRecovered();

  void homingTimedOut(String text);

  void homingRecovered();
}
