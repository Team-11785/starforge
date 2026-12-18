package org.team11785.starforge.mechanism.seed;

import org.littletonrobotics.junction.Logger;

/**
 * Logs {@code <Name>/ExternalEncoder/Disagreement<Unit>}, {@code .../Reseeds} and {@code
 * .../SkipDetected}. The encoder's own inputs ({@code AngleRadians}, {@code Connected}) are logged
 * by its {@code AdvantageKitInputsLog} under the same {@code <Name>/ExternalEncoder} prefix.
 */
public class AdvantageKitSeedRecorder implements SeedRecorder {
  private static final String PREFIX = "/ExternalEncoder/";
  private static final String DISAGREEMENT = "Disagreement";
  private static final String RESEEDS = "Reseeds";
  private static final String SKIP_DETECTED = "SkipDetected";

  private final String disagreementKey;
  private final String reseedsKey;
  private final String skipKey;

  /**
   * @param unit "Radians" for a pivot, "Meters" for an elevator
   */
  public AdvantageKitSeedRecorder(String mechanismName, String unit) {
    String prefix = mechanismName + PREFIX;
    disagreementKey = prefix + DISAGREEMENT + unit;
    reseedsKey = prefix + RESEEDS;
    skipKey = prefix + SKIP_DETECTED;
  }

  @Override
  public void record(double disagreement, int reseeds, boolean skipDetected) {
    Logger.recordOutput(disagreementKey, disagreement);
    Logger.recordOutput(reseedsKey, reseeds);
    Logger.recordOutput(skipKey, skipDetected);
  }
}
