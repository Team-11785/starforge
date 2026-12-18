package org.team11785.starforge.feedback.led.io;

import com.ctre.phoenix6.controls.EmptyAnimation;
import com.ctre.phoenix6.controls.LarsonAnimation;
import com.ctre.phoenix6.controls.SingleFadeAnimation;
import com.ctre.phoenix6.controls.SolidColor;
import com.ctre.phoenix6.controls.StrobeAnimation;
import org.team11785.starforge.feedback.led.pattern.BlinkPattern;
import org.team11785.starforge.feedback.led.pattern.BreathePattern;
import org.team11785.starforge.feedback.led.pattern.ChasePattern;
import org.team11785.starforge.feedback.led.pattern.LedPattern;
import org.team11785.starforge.feedback.led.pattern.LedPatternVisitor;
import org.team11785.starforge.feedback.led.pattern.LedPixels;
import org.team11785.starforge.feedback.led.pattern.ProgressBarPattern;
import org.team11785.starforge.feedback.led.pattern.SolidPattern;

/**
 * Turns one segment's pattern into CANdle controls. Blink, breathe and chase run on the CANdle as
 * strobe, single-fade and Larson animations, sent once when the state changes. Solid and progress
 * bar are solid-color runs, sent when they change. Any other pattern is sent as runs of equal
 * rendered pixels. Every request object is reused; all are one-shot (0 Hz).
 */
final class CandleSegmentWriter implements LedPatternVisitor {
  private static final double ONE_SHOT = 0;

  private final CandleOutput output;
  private final CandleColorCache colors = new CandleColorCache();
  private final SolidColor solid = new SolidColor(0, 0).withUpdateFreqHz(ONE_SHOT);
  private final StrobeAnimation strobe = new StrobeAnimation(0, 0).withUpdateFreqHz(ONE_SHOT);
  private final SingleFadeAnimation fade = new SingleFadeAnimation(0, 0).withUpdateFreqHz(ONE_SHOT);
  private final LarsonAnimation larson = new LarsonAnimation(0, 0).withUpdateFreqHz(ONE_SHOT);
  private final EmptyAnimation stop = new EmptyAnimation(0).withUpdateFreqHz(ONE_SHOT);

  private int slot;
  private int firstLed;
  private int firstPixel;
  private int length;
  private boolean stateChanged;
  private LedPixels pixels;
  private CandleSegmentMemory memory;

  CandleSegmentWriter(CandleOutput output) {
    this.output = output;
  }

  void write(SegmentTarget target, LedPattern pattern, boolean changed, LedPixels frame) {
    aim(target, changed, frame);
    if (changed) {
      stopAnimation();
      memory.forget();
    }
    pattern.accept(this);
  }

  private void aim(SegmentTarget target, boolean changed, LedPixels frame) {
    slot = target.slot();
    firstLed = target.firstLed();
    firstPixel = target.firstPixel();
    length = target.length();
    memory = target.memory();
    stateChanged = changed;
    pixels = frame;
  }

  @Override
  public void visitSolid(SolidPattern pattern) {
    if (stateChanged) {
      sendSolid(0, length, pattern.color());
    }
  }

  @Override
  public void visitBlink(BlinkPattern pattern) {
    if (stateChanged) {
      strobe.LEDStartIndex = firstLed;
      strobe.LEDEndIndex = lastLed();
      strobe.Slot = slot;
      strobe.Color = colors.colorFor(pattern.onColor());
      strobe.FrameRate = CandleAnimationRates.strobeFrameRate(pattern.periodSeconds());
      output.send(strobe);
    }
  }

  @Override
  public void visitBreathe(BreathePattern pattern) {
    if (stateChanged) {
      fade.LEDStartIndex = firstLed;
      fade.LEDEndIndex = lastLed();
      fade.Slot = slot;
      fade.Color = colors.colorFor(pattern.color());
      fade.FrameRate = CandleAnimationRates.fadeFrameRate(pattern.periodSeconds());
      output.send(fade);
    }
  }

  @Override
  public void visitChase(ChasePattern pattern) {
    if (stateChanged) {
      larson.LEDStartIndex = firstLed;
      larson.LEDEndIndex = lastLed();
      larson.Slot = slot;
      larson.Color = colors.colorFor(pattern.color());
      larson.Size = CandleAnimationRates.larsonSize(pattern.litLength());
      larson.FrameRate = CandleAnimationRates.larsonFrameRate(pattern.ledsPerSecond());
      output.send(larson);
    }
  }

  @Override
  public void visitProgressBar(ProgressBarPattern pattern) {
    int filled = pattern.filledCount(length);
    if (memory.isFilledCountSent(filled)) {
      return;
    }
    sendSolid(0, filled, pattern.fillColor());
    sendSolid(filled, length - filled, pattern.emptyColor());
    memory.rememberFilledCount(filled);
  }

  @Override
  public void visitRendered(LedPattern pattern) {
    int[] sent = memory.sentPixels();
    if (memory.hasSentPixels() && pixels.rangeEquals(firstPixel, length, sent)) {
      return;
    }
    sendRunsOfEqualPixels();
    pixels.copyRange(firstPixel, length, sent);
    memory.markPixelsSent();
  }

  private void sendRunsOfEqualPixels() {
    int runStart = 0;
    for (int offset = 1; offset <= length; offset++) {
      boolean runEnds =
          offset == length || pixels.get(firstPixel + offset) != pixels.get(firstPixel + runStart);
      if (runEnds) {
        sendSolid(runStart, offset - runStart, pixels.get(firstPixel + runStart));
        runStart = offset;
      }
    }
  }

  private void sendSolid(int offset, int count, int color) {
    if (count <= 0) {
      return;
    }
    solid.LEDStartIndex = firstLed + offset;
    solid.LEDEndIndex = firstLed + offset + count - 1;
    solid.Color = colors.colorFor(color);
    output.send(solid);
  }

  private void stopAnimation() {
    stop.Slot = slot;
    output.send(stop);
  }

  private int lastLed() {
    return firstLed + length - 1;
  }
}
