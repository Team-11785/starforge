package org.team11785.starforge.feedback.led.pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LedPatternsTest {
  private static final int LENGTH = 10;
  private static final int OFFSET = 5;

  private LedPixels pixels;

  @BeforeEach
  void setUp() {
    pixels = new LedPixels(OFFSET + LENGTH + OFFSET);
  }

  @Test
  void solidFillsOnlyItsRange() {
    new SolidPattern(RgbColor.GREEN).render(pixels, OFFSET, LENGTH, 0);
    assertEquals(RgbColor.OFF, pixels.get(OFFSET - 1));
    assertEquals(RgbColor.GREEN, pixels.get(OFFSET));
    assertEquals(RgbColor.GREEN, pixels.get(OFFSET + LENGTH - 1));
    assertEquals(RgbColor.OFF, pixels.get(OFFSET + LENGTH));
  }

  @Test
  void blinkIsOnForTheFirstHalfOfEachPeriod() {
    BlinkPattern blink = new BlinkPattern(RgbColor.RED, RgbColor.OFF, 1.0);
    blink.render(pixels, OFFSET, LENGTH, 0.25);
    assertEquals(RgbColor.RED, pixels.get(OFFSET));
    blink.render(pixels, OFFSET, LENGTH, 0.75);
    assertEquals(RgbColor.OFF, pixels.get(OFFSET));
    blink.render(pixels, OFFSET, LENGTH, 3.1);
    assertEquals(RgbColor.RED, pixels.get(OFFSET));
  }

  @Test
  void breatheIsDarkAtTheStartAndFullAtHalfPeriod() {
    BreathePattern breathe = new BreathePattern(RgbColor.BLUE, 2.0);
    assertEquals(RgbColor.OFF, breathe.colorAt(0));
    assertEquals(RgbColor.BLUE, breathe.colorAt(1.0));
    int quarter = breathe.colorAt(0.5);
    assertEquals(128, RgbColor.blue(quarter), 2);
  }

  @Test
  void chaseMovesOneLedPerStep() {
    ChasePattern chase = new ChasePattern(RgbColor.WHITE, RgbColor.OFF, 1, 4, 10);
    chase.render(pixels, 0, LENGTH, 0);
    assertEquals(RgbColor.WHITE, pixels.get(0));
    assertEquals(RgbColor.OFF, pixels.get(1));
    assertEquals(RgbColor.WHITE, pixels.get(4));
    chase.render(pixels, 0, LENGTH, 0.1);
    assertEquals(RgbColor.OFF, pixels.get(0));
    assertEquals(RgbColor.WHITE, pixels.get(1));
  }

  @Test
  void progressBarFillsTheFractionAndClamps() {
    FixedProgress progress = new FixedProgress();
    ProgressBarPattern bar = new ProgressBarPattern(RgbColor.YELLOW, RgbColor.OFF, progress);
    progress.value = 0.3;
    bar.render(pixels, OFFSET, LENGTH, 0);
    assertEquals(RgbColor.YELLOW, pixels.get(OFFSET + 2));
    assertEquals(RgbColor.OFF, pixels.get(OFFSET + 3));
    progress.value = 1.7;
    assertEquals(LENGTH, bar.filledCount(LENGTH));
    progress.value = -1;
    assertEquals(0, bar.filledCount(LENGTH));
  }

  @Test
  void colorsPackAndScale() {
    int color = RgbColor.pack(10, 20, 300);
    assertEquals(10, RgbColor.red(color));
    assertEquals(20, RgbColor.green(color));
    assertEquals(255, RgbColor.blue(color));
    assertEquals(RgbColor.pack(5, 10, 128), RgbColor.scaled(color, 0.5));
  }

  @Test
  void pixelRangeViewWritesIntoItsWindow() {
    PixelRangeView view = new PixelRangeView();
    view.aim(pixels, OFFSET, LENGTH);
    view.setRGB(0, 1, 2, 3);
    assertEquals(LENGTH, view.getLength());
    assertEquals(RgbColor.pack(1, 2, 3), pixels.get(OFFSET));
    assertEquals(2, view.getGreen(0));
  }
}
