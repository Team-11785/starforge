package org.team11785.starforge.hardware.rev;

import com.revrobotics.REVLibError;

/** One try of a Spark setup call that {@link SparkRetry} may repeat. */
public interface SparkAttempt {
  REVLibError attempt();
}
