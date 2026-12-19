package org.team11785.starforge.hardware.rev;

import com.revrobotics.REVLibError;

/** Remembers the last failure it was told about. */
class RecordingSparkAlarm implements SparkRetryAlarm {
  int raiseCount = 0;
  String lastCall = null;
  REVLibError lastError = null;

  @Override
  public void raise(String failedCall, REVLibError lastError) {
    raiseCount++;
    lastCall = failedCall;
    this.lastError = lastError;
  }
}
