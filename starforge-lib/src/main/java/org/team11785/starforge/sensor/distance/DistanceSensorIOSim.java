package org.team11785.starforge.sensor.distance;

import org.team11785.starforge.sensor.SimMeasurementNoise;

/**
 * A simulated distance sensor reading a {@link SimDistanceSource} with seeded noise, random
 * dropouts and range limits. {@link #setConnected} unplugs it for a test.
 */
public class DistanceSensorIOSim implements DistanceSensorIO {
  private static final double FULL_SIGNAL = 1.0;
  private static final double NO_SIGNAL = 0.0;

  private final SimDistanceSource source;
  private final SimMeasurementNoise noise;
  private final DistanceRange range;
  private boolean connected = true;

  public DistanceSensorIOSim(SimDistanceSource source, SimDistanceSettings settings) {
    this.source = source;
    noise =
        new SimMeasurementNoise(
            settings.noiseMeters(), settings.dropoutProbability(), settings.seed());
    range = settings.range();
  }

  public void setConnected(boolean pluggedIn) {
    connected = pluggedIn;
  }

  @Override
  public void updateInputs(DistanceSensorIOInputs inputs) {
    boolean measured = connected && !noise.droppedOut();
    DistanceInputsFill.fill(
        inputs,
        noise.noisy(source.trueDistanceMeters()),
        measured,
        connected,
        measured ? FULL_SIGNAL : NO_SIGNAL,
        range);
  }
}
