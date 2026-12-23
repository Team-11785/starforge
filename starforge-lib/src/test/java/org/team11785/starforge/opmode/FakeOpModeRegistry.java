package org.team11785.starforge.opmode;

import java.util.ArrayList;
import java.util.List;

/** Lists OpModes in memory; the id is the position in the list, counted from 1. */
class FakeOpModeRegistry implements OpModeRegistry {
  final List<String> names = new ArrayList<>();
  long selected = NONE;

  void select(String name) {
    selected = names.indexOf(name) + 1L;
  }

  @Override
  public long add(String name, String group) {
    names.add(name);
    return names.size();
  }

  @Override
  public long selectedId() {
    return selected;
  }
}
