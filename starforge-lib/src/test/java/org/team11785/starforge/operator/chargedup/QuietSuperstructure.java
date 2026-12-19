package org.team11785.starforge.operator.chargedup;

import org.team11785.starforge.mechanism.enable.EnableState;
import org.team11785.starforge.superstructure.SuperstructureAlarms;

/** Always enabled, and alarms go nowhere: the sim test's robot state. */
final class QuietSuperstructure implements EnableState, SuperstructureAlarms {
  @Override
  public boolean isEnabled() {
    return true;
  }

  @Override
  public void edgeTimedOut(String text) {}

  @Override
  public void edgeRecovered() {}

  @Override
  public void homingTimedOut(String text) {}

  @Override
  public void homingRecovered() {}
}
