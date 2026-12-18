package org.team11785.starforge.feedback.led.io;

import com.ctre.phoenix6.controls.EmptyAnimation;
import com.ctre.phoenix6.controls.LarsonAnimation;
import com.ctre.phoenix6.controls.SingleFadeAnimation;
import com.ctre.phoenix6.controls.SolidColor;
import com.ctre.phoenix6.controls.StrobeAnimation;
import java.util.ArrayList;
import java.util.List;

/** Writes each control it is sent as one line, for the test to compare. */
class RecordingCandleOutput implements CandleOutput {
  final List<String> sent = new ArrayList<>();

  @Override
  public void send(SolidColor request) {
    sent.add(
        "solid "
            + request.LEDStartIndex
            + "-"
            + request.LEDEndIndex
            + " "
            + request.Color.toHexString());
  }

  @Override
  public void send(StrobeAnimation request) {
    sent.add("strobe slot " + request.Slot + " " + request.FrameRate + " Hz");
  }

  @Override
  public void send(SingleFadeAnimation request) {
    sent.add("fade slot " + request.Slot + " " + request.FrameRate + " Hz");
  }

  @Override
  public void send(LarsonAnimation request) {
    sent.add("larson slot " + request.Slot + " size " + request.Size);
  }

  @Override
  public void send(EmptyAnimation request) {
    sent.add("stop slot " + request.Slot);
  }
}
