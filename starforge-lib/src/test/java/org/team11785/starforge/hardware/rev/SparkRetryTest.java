package org.team11785.starforge.hardware.rev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.revrobotics.REVLibError;
import org.junit.jupiter.api.Test;

class SparkRetryTest {
  private static final String CALL = "applying the configuration";
  private static final int NEVER_SUCCEEDS = Integer.MAX_VALUE;

  private final RecordingSparkAlarm alarm = new RecordingSparkAlarm();
  private final SparkRetry retry = new SparkRetry(alarm);

  @Test
  void successOnTheFirstTryRaisesNothing() {
    ScriptedSparkAttempt attempt = new ScriptedSparkAttempt(0);

    assertTrue(retry.retry(CALL, attempt));
    assertEquals(1, attempt.tries);
    assertEquals(0, alarm.raiseCount);
  }

  @Test
  void successOnTheLastTryRaisesNothing() {
    ScriptedSparkAttempt attempt = new ScriptedSparkAttempt(SparkRetry.MAX_ATTEMPTS - 1);

    assertTrue(retry.retry(CALL, attempt));
    assertEquals(0, alarm.raiseCount);
  }

  @Test
  void givingUpRaisesTheAlarmWithTheCallAndLastError() {
    ScriptedSparkAttempt attempt = new ScriptedSparkAttempt(NEVER_SUCCEEDS);

    assertFalse(retry.retry(CALL, attempt));
    assertEquals(SparkRetry.MAX_ATTEMPTS, attempt.tries);
    assertEquals(1, alarm.raiseCount);
    assertEquals(CALL, alarm.lastCall);
    assertEquals(REVLibError.kTimeout, alarm.lastError);
  }

  @Test
  void eachFailedCallRaisesAgain() {
    retry.retry(CALL, new ScriptedSparkAttempt(NEVER_SUCCEEDS));
    retry.retry(CALL, new ScriptedSparkAttempt(NEVER_SUCCEEDS));

    assertEquals(2, alarm.raiseCount);
  }
}
