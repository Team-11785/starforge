package org.team11785.starforge.sensor;

/** Logs nothing: for tests, which cannot load AdvantageKit. */
public class NoInputsLog implements InputsLog {
  @Override
  public void process() {}
}
