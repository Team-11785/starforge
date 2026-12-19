package org.team11785.starforge.hardware.rev;

import com.revrobotics.REVLibError;

/** Told when {@link SparkRetry} has used every attempt and the call still failed. */
public interface SparkRetryAlarm {
  void raise(String failedCall, REVLibError lastError);
}
