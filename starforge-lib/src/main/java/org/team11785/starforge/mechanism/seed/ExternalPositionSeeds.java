package org.team11785.starforge.mechanism.seed;

import org.team11785.starforge.sensor.encoder.AbsoluteEncoder;

/** Seeds wired the usual way on a robot: a WPILib alert and AdvantageKit logging. */
public final class ExternalPositionSeeds {
  private static final String RADIANS = "Radians";
  private static final String METERS = "Meters";

  private ExternalPositionSeeds() {}

  /** A pivot seeded and checked by an absolute encoder on its shaft. */
  public static ExternalPositionSeed pivot(
      String name, AbsoluteEncoder encoder, ExternalPositionSeedSettings settings) {
    return new ExternalPositionSeed(
        new AbsoluteEncoderPosition(encoder),
        settings,
        new AlertBeltSkipAlarm(name),
        new AdvantageKitSeedRecorder(name, RADIANS));
  }

  /** An elevator seeded and checked by any position source (linear absolute, limit switch). */
  public static ExternalPositionSeed elevator(
      String name, ExternalPositionSource source, ExternalPositionSeedSettings settings) {
    return new ExternalPositionSeed(
        source, settings, new AlertBeltSkipAlarm(name), new AdvantageKitSeedRecorder(name, METERS));
  }
}
