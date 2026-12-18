package org.team11785.starforge.feedback.led.io;

import com.ctre.phoenix6.configs.CANdleConfiguration;
import com.ctre.phoenix6.controls.EmptyAnimation;
import com.ctre.phoenix6.controls.LarsonAnimation;
import com.ctre.phoenix6.controls.SingleFadeAnimation;
import com.ctre.phoenix6.controls.SolidColor;
import com.ctre.phoenix6.controls.StrobeAnimation;
import com.ctre.phoenix6.hardware.CANdle;

/** A real CANdle on Phoenix 6, configured once from a {@link CandleConfig}. */
public class PhoenixCandleOutput implements CandleOutput {
  private final CANdle candle;

  public PhoenixCandleOutput(CandleConfig config) {
    candle = new CANdle(config.canId(), config.canBus());
    candle.getConfigurator().apply(configurationFor(config));
  }

  private static CANdleConfiguration configurationFor(CandleConfig config) {
    CANdleConfiguration configuration = new CANdleConfiguration();
    configuration.LED.StripType = config.stripType();
    configuration.LED.BrightnessScalar = config.brightnessScalar();
    return configuration;
  }

  @Override
  public void send(SolidColor request) {
    candle.setControl(request);
  }

  @Override
  public void send(StrobeAnimation request) {
    candle.setControl(request);
  }

  @Override
  public void send(SingleFadeAnimation request) {
    candle.setControl(request);
  }

  @Override
  public void send(LarsonAnimation request) {
    candle.setControl(request);
  }

  @Override
  public void send(EmptyAnimation request) {
    candle.setControl(request);
  }
}
