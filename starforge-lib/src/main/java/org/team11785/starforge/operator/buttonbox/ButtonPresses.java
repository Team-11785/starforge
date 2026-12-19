package org.team11785.starforge.operator.buttonbox;

/** A HID's buttons, read as presses, behind an interface so tests need no Driver Station. */
public interface ButtonPresses {
  /** True once per press: on the first read after the button went down. */
  boolean wasPressed(int button);

  boolean isConnected();
}
