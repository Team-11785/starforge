package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.StatusCode;

/** Told when {@link PhoenixRetry} has used every attempt and the call still failed. */
public interface RetryFailureAlarm {
  void raise(String failedCall, StatusCode lastStatus);
}
