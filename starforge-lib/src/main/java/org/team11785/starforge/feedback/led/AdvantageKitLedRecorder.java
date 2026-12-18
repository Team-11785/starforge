package org.team11785.starforge.feedback.led;

import java.util.List;
import org.littletonrobotics.junction.Logger;

/**
 * Records {@code LEDs/<segment>/State}, {@code Priority} and {@code Pixels} (packed {@code
 * 0xRRGGBB} ints) as AdvantageKit outputs. The keys are built once, here.
 */
public class AdvantageKitLedRecorder implements LedStatusRecorder {
  private static final String ROOT = "LEDs/";

  private final String[] stateKeys;
  private final String[] priorityKeys;
  private final String[] pixelKeys;

  public AdvantageKitLedRecorder(List<LedSegment> segments) {
    int count = segments.size();
    stateKeys = new String[count];
    priorityKeys = new String[count];
    pixelKeys = new String[count];
    for (int index = 0; index < count; index++) {
      String prefix = ROOT + segments.get(index).name() + "/";
      stateKeys[index] = prefix + "State";
      priorityKeys[index] = prefix + "Priority";
      pixelKeys[index] = prefix + "Pixels";
    }
  }

  @Override
  public void record(int segmentIndex, LedState state, int[] segmentPixels) {
    Logger.recordOutput(stateKeys[segmentIndex], state.name());
    Logger.recordOutput(priorityKeys[segmentIndex], state.priority());
    Logger.recordOutput(pixelKeys[segmentIndex], segmentPixels);
  }
}
