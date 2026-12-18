package org.team11785.starforge.sensor.encoder;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.hardware.ParentDevice;
import edu.wpi.first.math.filter.Debouncer;
import edu.wpi.first.math.filter.Debouncer.DebounceType;
import edu.wpi.first.units.measure.Angle;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;

/**
 * A CANcoder read on the roboRIO. For a pivot whose Talon can use the CANcoder directly, prefer
 * {@code PivotEncoder.fusedCANcoder}; this class is for a CANcoder the Talon cannot reach (another
 * bus, a TalonFXS-free design) or a second check sensor. Its signal joins the shared refresh.
 */
public class AbsoluteEncoderIOCANcoder implements AbsoluteEncoderIO {
  private static final double DISCONNECT_DEBOUNCE_SECONDS = 0.5;

  private final StatusSignal<Angle> absolutePosition;
  private final AbsoluteEncoderReading reading;
  private final Debouncer connectedDebounce =
      new Debouncer(DISCONNECT_DEBOUNCE_SECONDS, DebounceType.kFalling);

  public AbsoluteEncoderIOCANcoder(CANcoderEncoderConfig config, PhoenixContext phoenix) {
    CANcoder cancoder = new CANcoder(config.encoder().channel(), new CANBus(config.busName()));
    absolutePosition = cancoder.getAbsolutePosition();
    BaseStatusSignal.setUpdateFrequencyForAll(
        phoenix.settings().controlSignalHz(), absolutePosition);
    ParentDevice.optimizeBusUtilizationForAll(cancoder);
    phoenix.signals().register(config.busName(), absolutePosition);
    reading = new AbsoluteEncoderReading(config.encoder());
  }

  @Override
  public void updateInputs(AbsoluteEncoderIOInputs inputs) {
    boolean connected = connectedDebounce.calculate(absolutePosition.getStatus().isOK());
    reading.fill(inputs, absolutePosition.getValueAsDouble(), connected);
  }
}
