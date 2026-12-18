package org.team11785.starforge.feedback.led.io;

import com.ctre.phoenix6.controls.EmptyAnimation;
import com.ctre.phoenix6.controls.LarsonAnimation;
import com.ctre.phoenix6.controls.SingleFadeAnimation;
import com.ctre.phoenix6.controls.SolidColor;
import com.ctre.phoenix6.controls.StrobeAnimation;

/** The CANdle controls Starforge sends, behind an interface so the translation is testable. */
public interface CandleOutput {
  void send(SolidColor request);

  void send(StrobeAnimation request);

  void send(SingleFadeAnimation request);

  void send(LarsonAnimation request);

  void send(EmptyAnimation request);
}
