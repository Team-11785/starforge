package org.team11785.starforge.mechanism.steptest;

import org.team11785.starforge.tuning.StepResponse;

/** Formats a step test result for the console. */
public final class StepTestReport {
  private static final String PASS = "PASS";
  private static final String FAIL = "FAIL";

  private StepTestReport() {}

  public static String describe(String mechanismName, StepResponse response, boolean passed) {
    return mechanismName
        + " step test: reach "
        + response.reachSeconds()
        + " s, settle "
        + response.settleSeconds()
        + " s, overshoot "
        + response.overshoot()
        + " -> "
        + (passed ? PASS : FAIL);
  }
}
