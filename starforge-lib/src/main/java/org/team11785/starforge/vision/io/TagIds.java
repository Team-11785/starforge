package org.team11785.starforge.vision.io;

import java.util.Set;

/** Turns the tag ids a camera saw into the int array its logged inputs hold. */
public final class TagIds {
  private TagIds() {}

  public static int[] toArray(Set<Integer> tagIds) {
    int[] array = new int[tagIds.size()];
    int index = 0;
    for (int id : tagIds) {
      array[index++] = id;
    }
    return array;
  }
}
