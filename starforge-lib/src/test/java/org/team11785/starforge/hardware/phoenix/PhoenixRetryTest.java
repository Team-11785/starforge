package org.team11785.starforge.hardware.phoenix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ctre.phoenix6.StatusCode;
import org.junit.jupiter.api.Test;

class PhoenixRetryTest {
  private static final String CALL = "applying the configuration";
  private static final int NEVER_SUCCEEDS = Integer.MAX_VALUE;

  private final RecordingAlarm alarm = new RecordingAlarm();
  private final PhoenixRetry retry = new PhoenixRetry(alarm);

  @Test
  void successOnTheFirstTryRaisesNothing() {
    ScriptedAttempt attempt = new ScriptedAttempt(0);

    assertTrue(retry.retry(CALL, attempt));
    assertEquals(1, attempt.tries);
    assertEquals(0, alarm.raiseCount);
  }

  @Test
  void successOnTheLastTryRaisesNothing() {
    ScriptedAttempt attempt = new ScriptedAttempt(PhoenixRetry.MAX_ATTEMPTS - 1);

    assertTrue(retry.retry(CALL, attempt));
    assertEquals(0, alarm.raiseCount);
  }

  @Test
  void givingUpRaisesTheAlarmWithTheCallAndLastStatus() {
    ScriptedAttempt attempt = new ScriptedAttempt(NEVER_SUCCEEDS);

    assertFalse(retry.retry(CALL, attempt));
    assertEquals(PhoenixRetry.MAX_ATTEMPTS, attempt.tries);
    assertEquals(1, alarm.raiseCount);
    assertEquals(CALL, alarm.lastCall);
    assertEquals(StatusCode.RxTimeout, alarm.lastStatus);
  }

  @Test
  void eachFailedCallRaisesAgain() {
    retry.retry(CALL, new ScriptedAttempt(NEVER_SUCCEEDS));
    retry.retry(CALL, new ScriptedAttempt(NEVER_SUCCEEDS));

    assertEquals(2, alarm.raiseCount);
  }
}
