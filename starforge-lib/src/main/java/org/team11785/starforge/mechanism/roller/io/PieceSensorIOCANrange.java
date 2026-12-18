package org.team11785.starforge.mechanism.roller.io;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.CANrangeConfiguration;
import com.ctre.phoenix6.hardware.CANrange;
import com.ctre.phoenix6.hardware.ParentDevice;
import edu.wpi.first.math.filter.Debouncer;
import edu.wpi.first.math.filter.Debouncer.DebounceType;
import org.team11785.starforge.hardware.phoenix.CANrangeConfigurationAttempt;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.PhoenixRetry;

/**
 * A CANrange (Phoenix 6) used as a piece sensor through its proximity detection. Its signal joins
 * the shared once-per-loop refresh.
 */
public class PieceSensorIOCANrange implements PieceSensorIO {
  private static final double DISCONNECT_DEBOUNCE_SECONDS = 0.5;
  private static final String SENSOR_KIND = "Piece CANrange";
  private static final String APPLY_CONFIGURATION = "applying the configuration";

  private final StatusSignal<Boolean> detected;
  private final Debouncer connectedDebounce =
      new Debouncer(DISCONNECT_DEBOUNCE_SECONDS, DebounceType.kFalling);

  public PieceSensorIOCANrange(CANrangeConfig config, PhoenixContext phoenix) {
    CANrange sensor = new CANrange(config.canId(), new CANBus(config.busName()));
    PhoenixRetry.forDevice(SENSOR_KIND, config.canId(), config.busName())
        .retry(
            APPLY_CONFIGURATION, new CANrangeConfigurationAttempt(sensor, configuration(config)));
    detected = sensor.getIsDetected();
    BaseStatusSignal.setUpdateFrequencyForAll(phoenix.settings().controlSignalHz(), detected);
    ParentDevice.optimizeBusUtilizationForAll(sensor);
    phoenix.signals().register(config.busName(), detected);
  }

  @Override
  public void updateInputs(PieceSensorIOInputs inputs) {
    inputs.tripped = detected.getValue();
    inputs.connected = connectedDebounce.calculate(detected.getStatus().isOK());
  }

  private static CANrangeConfiguration configuration(CANrangeConfig config) {
    CANrangeConfiguration configuration = new CANrangeConfiguration();
    configuration.ProximityParams.ProximityThreshold = config.proximityThresholdMeters();
    configuration.ProximityParams.ProximityHysteresis = config.proximityHysteresisMeters();
    return configuration;
  }
}
