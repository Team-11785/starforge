package org.team11785.starforge.mechanism.steptest;

import java.util.Locale;
import org.team11785.starforge.tuning.StepResponse;

/** Formats a step test result for the console, to three decimals. */
public final class StepTestReport {
  private static final String PASS = "PASS";
  private static final String FAIL = "FAIL";
  private static final String FORMAT =
      "%s step test: reach %.3f s, settle %.3f s, overshoot %.3f -> %s";

  private StepTestReport() {}

  public static String describe(String mechanismName, StepResponse response, boolean passed) {
    return String.format(
        Locale.ROOT,
        FORMAT,
        mechanismName,
        response.reachSeconds(),
        response.settleSeconds(),
        response.overshoot(),
        passed ? PASS : FAIL);
  }
}
