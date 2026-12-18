package org.team11785.starforge.sensor.distance;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.CANrangeConfiguration;
import com.ctre.phoenix6.hardware.CANrange;
import com.ctre.phoenix6.hardware.ParentDevice;
import com.ctre.phoenix6.signals.MeasurementHealthValue;
import edu.wpi.first.math.filter.Debouncer;
import edu.wpi.first.math.filter.Debouncer.DebounceType;
import edu.wpi.first.units.measure.Distance;
import org.team11785.starforge.hardware.phoenix.CANrangeConfigurationAttempt;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.PhoenixRetry;

/**
 * A CANrange (Phoenix 6) as a distance sensor. A reading is valid when its signals are fresh, the
 * measurement health is not Bad and the distance is in range. Its signals join the shared
 * once-per-loop refresh, like {@code PieceSensorIOCANrange}.
 */
public class DistanceSensorIOCANrange implements DistanceSensorIO {
  private static final double DISCONNECT_DEBOUNCE_SECONDS = 0.5;
  private static final String SENSOR_KIND = "Distance CANrange";
  private static final String APPLY_CONFIGURATION = "applying the configuration";

  private final StatusSignal<Distance> distance;
  private final StatusSignal<Double> signalStrength;
  private final StatusSignal<MeasurementHealthValue> health;
  private final BaseStatusSignal[] signals;
  private final DistanceRange range;
  private final Debouncer connectedDebounce =
      new Debouncer(DISCONNECT_DEBOUNCE_SECONDS, DebounceType.kFalling);

  public DistanceSensorIOCANrange(CANrangeDistanceConfig config, PhoenixContext phoenix) {
    CANrange sensor = new CANrange(config.canId(), new CANBus(config.busName()));
    PhoenixRetry.forDevice(SENSOR_KIND, config.canId(), config.busName())
        .retry(
            APPLY_CONFIGURATION,
            new CANrangeConfigurationAttempt(sensor, new CANrangeConfiguration()));
    distance = sensor.getDistance();
    signalStrength = sensor.getSignalStrength();
    health = sensor.getMeasurementHealth();
    signals = new BaseStatusSignal[] {distance, signalStrength, health};
    range = config.range();
    BaseStatusSignal.setUpdateFrequencyForAll(phoenix.settings().controlSignalHz(), signals);
    ParentDevice.optimizeBusUtilizationForAll(sensor);
    phoenix.signals().register(config.busName(), signals);
  }

  @Override
  public void updateInputs(DistanceSensorIOInputs inputs) {
    boolean fresh = BaseStatusSignal.isAllGood(signals);
    boolean connected = connectedDebounce.calculate(fresh);
    boolean measured = fresh && health.getValue() != MeasurementHealthValue.Bad;
    DistanceInputsFill.fill(
        inputs,
        distance.getValueAsDouble(),
        measured,
        connected,
        signalStrength.getValueAsDouble(),
        range);
  }
}
