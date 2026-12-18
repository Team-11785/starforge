package org.team11785.starforge.sensor.encoder;

import org.team11785.starforge.sensor.MechanismTruth;
import org.team11785.starforge.sensor.Quantizer;
import org.team11785.starforge.sensor.SimMeasurementNoise;

/**
 * A simulated quadrature encoder: it counts how far the mechanism truly moved since boot (or the
 * last reset), quantized to the encoder's 4x counts, plus the boot offset and noise.
 */
public class RelativeEncoderIOSim implements RelativeEncoderIO {
  private static final double EDGES_PER_CYCLE = 4.0;
  private static final double NO_DROPOUTS = 0.0;

  private final MechanismTruth truth;
  private final SimMeasurementNoise noise;
  private final double countsPerUnit;
  private double truthAtZero;
  private double readingAtZero;

  public RelativeEncoderIOSim(
      MechanismTruth truth, QuadratureEncoderConfig config, SimEncoderSettings settings) {
    this.truth = truth;
    noise = new SimMeasurementNoise(settings.noise(), NO_DROPOUTS, settings.seed());
    countsPerUnit =
        config.cyclesPerRevolution() * EDGES_PER_CYCLE / config.mechanismUnitsPerSensorRotation();
    truthAtZero = truth.position();
    readingAtZero = settings.bootOffset();
  }

  @Override
  public void updateInputs(RelativeEncoderIOInputs inputs) {
    double moved = truth.position() - truthAtZero;
    inputs.position = noise.noisy(Quantizer.toCounts(moved, countsPerUnit) + readingAtZero);
    inputs.velocity = truth.velocity();
  }

  @Override
  public void resetPosition(double position) {
    truthAtZero = truth.position();
    readingAtZero = position;
  }
}
