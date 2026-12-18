package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.StatusCode;

/** Remembers the last failure it was told about. */
class RecordingAlarm implements RetryFailureAlarm {
  int raiseCount = 0;
  String lastCall = null;
  StatusCode lastStatus = null;

  @Override
  public void raise(String failedCall, StatusCode lastStatus) {
    raiseCount++;
    lastCall = failedCall;
    this.lastStatus = lastStatus;
  }
}
