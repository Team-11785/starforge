package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.StatusCode;

/** One try of a Phoenix setup call that {@link PhoenixRetry} may repeat. */
public interface PhoenixAttempt {
  StatusCode attempt(double timeoutSeconds);
}
