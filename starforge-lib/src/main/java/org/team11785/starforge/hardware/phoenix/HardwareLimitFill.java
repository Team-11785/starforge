package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.configs.HardwareLimitSwitchConfigs;
import com.ctre.phoenix6.signals.ForwardLimitSourceValue;
import com.ctre.phoenix6.signals.ForwardLimitTypeValue;
import com.ctre.phoenix6.signals.ReverseLimitSourceValue;
import com.ctre.phoenix6.signals.ReverseLimitTypeValue;
import org.team11785.starforge.mechanism.config.HardwareLimits;
import org.team11785.starforge.mechanism.config.LimitSwitchSource;
import org.team11785.starforge.mechanism.config.LimitSwitchSourceType;
import org.team11785.starforge.mechanism.config.MechanismUnits;

/** Writes {@link HardwareLimits} into Phoenix 6's {@link HardwareLimitSwitchConfigs}. */
final class HardwareLimitFill {
  private static final String SPARK_SOURCE_TEXT =
      "A Talon FX cannot read a switch on a Spark data port";

  private HardwareLimitFill() {}

  static void fill(
      HardwareLimitSwitchConfigs configs, HardwareLimits limits, MechanismUnits units) {
    fillForward(configs, limits.forward(), units);
    fillReverse(configs, limits.reverse(), units);
  }

  private static void fillForward(
      HardwareLimitSwitchConfigs configs, LimitSwitchSource source, MechanismUnits units) {
    configs.ForwardLimitEnable = source.enabled();
    configs.ForwardLimitSource = forwardSource(source.type());
    configs.ForwardLimitRemoteSensorID = Math.max(source.remoteSensorId(), 0);
    configs.ForwardLimitType =
        source.normallyClosed()
            ? ForwardLimitTypeValue.NormallyClosed
            : ForwardLimitTypeValue.NormallyOpen;
    configs.ForwardLimitAutosetPositionEnable = source.enabled() && source.autosetPosition();
    configs.ForwardLimitAutosetPositionValue = units.toMechanismRotations(source.autosetValue());
  }

  private static void fillReverse(
      HardwareLimitSwitchConfigs configs, LimitSwitchSource source, MechanismUnits units) {
    configs.ReverseLimitEnable = source.enabled();
    configs.ReverseLimitSource = reverseSource(source.type());
    configs.ReverseLimitRemoteSensorID = Math.max(source.remoteSensorId(), 0);
    configs.ReverseLimitType =
        source.normallyClosed()
            ? ReverseLimitTypeValue.NormallyClosed
            : ReverseLimitTypeValue.NormallyOpen;
    configs.ReverseLimitAutosetPositionEnable = source.enabled() && source.autosetPosition();
    configs.ReverseLimitAutosetPositionValue = units.toMechanismRotations(source.autosetValue());
  }

  private static ForwardLimitSourceValue forwardSource(LimitSwitchSourceType type) {
    return switch (type) {
      case DISABLED -> ForwardLimitSourceValue.Disabled;
      case TALON_PIN -> ForwardLimitSourceValue.LimitSwitchPin;
      case REMOTE_CANDI_S1 -> ForwardLimitSourceValue.RemoteCANdiS1;
      case REMOTE_CANDI_S2 -> ForwardLimitSourceValue.RemoteCANdiS2;
      case REMOTE_CANCODER -> ForwardLimitSourceValue.RemoteCANcoder;
      case REMOTE_CANRANGE -> ForwardLimitSourceValue.RemoteCANrange;
      case SPARK_DATA_PORT -> throw new IllegalArgumentException(SPARK_SOURCE_TEXT);
    };
  }

  private static ReverseLimitSourceValue reverseSource(LimitSwitchSourceType type) {
    return switch (type) {
      case DISABLED -> ReverseLimitSourceValue.Disabled;
      case TALON_PIN -> ReverseLimitSourceValue.LimitSwitchPin;
      case REMOTE_CANDI_S1 -> ReverseLimitSourceValue.RemoteCANdiS1;
      case REMOTE_CANDI_S2 -> ReverseLimitSourceValue.RemoteCANdiS2;
      case REMOTE_CANCODER -> ReverseLimitSourceValue.RemoteCANcoder;
      case REMOTE_CANRANGE -> ReverseLimitSourceValue.RemoteCANrange;
      case SPARK_DATA_PORT -> throw new IllegalArgumentException(SPARK_SOURCE_TEXT);
    };
  }
}
