package org.team11785.starforge.operator;

import java.util.Arrays;

/**
 * Which targets already hold a piece, in grid order, so the app greys them out. The robot marks a
 * target after it scores there; nothing reads the field, so a miss must be cleared by hand.
 */
public class FilledTargets {
  private final TargetGrid grid;
  private final boolean[] filled;
  private int changeCount = 0;

  public FilledTargets(TargetGrid grid) {
    this.grid = grid;
    filled = new boolean[grid.targetCount()];
  }

  public void markFilled(int targetIndex) {
    set(targetIndex, true);
  }

  public void markEmpty(int targetIndex) {
    set(targetIndex, false);
  }

  public void markFilled(String targetId) {
    markFilled(requireIndex(targetId));
  }

  public boolean isFilled(int targetIndex) {
    return filled[targetIndex];
  }

  public void clear() {
    Arrays.fill(filled, false);
    changeCount++;
  }

  /** Goes up on every change, so a reader can skip work when nothing changed. */
  public int changeCount() {
    return changeCount;
  }

  /** The flags themselves, indexed like the grid's targets. Do not modify. */
  public boolean[] flags() {
    return filled;
  }

  private void set(int targetIndex, boolean value) {
    if (filled[targetIndex] != value) {
      filled[targetIndex] = value;
      changeCount++;
    }
  }

  private int requireIndex(String targetId) {
    int index = grid.indexOf(targetId);
    if (index == TargetGrid.NOT_FOUND) {
      throw new IllegalArgumentException("not a target of the grid: " + targetId);
    }
    return index;
  }
}
