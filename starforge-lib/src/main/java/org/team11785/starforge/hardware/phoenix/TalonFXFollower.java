package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.controls.Follower;
import com.ctre.phoenix6.hardware.ParentDevice;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.MotorAlignmentValue;
import edu.wpi.first.math.filter.Debouncer;
import edu.wpi.first.math.filter.Debouncer.DebounceType;
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Temperature;
import org.team11785.starforge.mechanism.config.CanMotorIds;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;

/** A Talon FX that copies the leader's output. */
public class TalonFXFollower implements FollowerMotor {
  private static final double DISCONNECT_DEBOUNCE_SECONDS = 0.5;
  private static final String FOLLOWER_KIND = "Follower Talon FX";

  private final StatusSignal<Current> statorCurrent;
  private final StatusSignal<Temperature> temperature;
  private final BaseStatusSignal[] healthSignals;
  private final Debouncer connectedDebounce =
      new Debouncer(DISCONNECT_DEBOUNCE_SECONDS, DebounceType.kFalling);

  public TalonFXFollower(MotorGroupConfig motors, PhoenixContext phoenix) {
    CanMotorIds ids = motors.ids();
    TalonFX talon = new TalonFX(ids.followerId(), new CANBus(ids.busName()));
    PhoenixRetry.forDevice(FOLLOWER_KIND, ids.followerId(), ids.busName())
        .applyConfiguration(talon, TalonFXConfigFactory.follower(motors));
    talon.setControl(new Follower(ids.leaderId(), alignment(ids)));
    statorCurrent = talon.getStatorCurrent();
    temperature = talon.getDeviceTemp();
    healthSignals = new BaseStatusSignal[] {statorCurrent, temperature};
    BaseStatusSignal.setUpdateFrequencyForAll(phoenix.settings().healthSignalHz(), healthSignals);
    ParentDevice.optimizeBusUtilizationForAll(talon);
    phoenix.signals().register(ids.busName(), healthSignals);
  }

  @Override
  public boolean connected() {
    return connectedDebounce.calculate(BaseStatusSignal.isAllGood(healthSignals));
  }

  @Override
  public double statorCurrentAmps() {
    return statorCurrent.getValueAsDouble();
  }

  @Override
  public double temperatureCelsius() {
    return temperature.getValueAsDouble();
  }

  private static MotorAlignmentValue alignment(CanMotorIds ids) {
    return ids.followerOpposesLeader() ? MotorAlignmentValue.Opposed : MotorAlignmentValue.Aligned;
  }
}
