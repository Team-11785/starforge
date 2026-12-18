package org.team11785.starforge.sensor.encoder;

import org.team11785.starforge.sensor.MechanismTruth;
import org.team11785.starforge.sensor.Quantizer;
import org.team11785.starforge.sensor.SimMeasurementNoise;

/**
 * A simulated absolute encoder on a simulated mechanism: it turns the true angle into the raw
 * rotations the real sensor would read (with noise, quantization and calibration error), then back
 * through the same conversion the real IO uses. {@link #setConnected} cuts its wire.
 */
public class AbsoluteEncoderIOSim implements AbsoluteEncoderIO {
  private static final double NO_DROPOUTS = 0.0;

  private final MechanismTruth truth;
  private final AbsoluteAngleConversion conversion;
  private final AbsoluteEncoderReading reading;
  private final SimMeasurementNoise noise;
  private final SimEncoderSettings settings;
  private boolean connected = true;

  public AbsoluteEncoderIOSim(
      MechanismTruth truth, AbsoluteEncoderConfig config, SimEncoderSettings settings) {
    this.truth = truth;
    this.settings = settings;
    conversion = new AbsoluteAngleConversion(config);
    reading = new AbsoluteEncoderReading(config);
    noise = new SimMeasurementNoise(settings.noise(), NO_DROPOUTS, settings.seed());
  }

  public void setConnected(boolean wired) {
    connected = wired;
  }

  @Override
  public void updateInputs(AbsoluteEncoderIOInputs inputs) {
    double sensedRadians = noise.noisy(truth.position() + settings.bootOffset());
    double raw =
        Quantizer.toCounts(
            conversion.toRawRotations(sensedRadians), settings.countsPerRevolution());
    reading.fill(inputs, raw, connected);
  }
}
