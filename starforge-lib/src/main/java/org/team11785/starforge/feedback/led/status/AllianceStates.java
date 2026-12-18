package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.feedback.led.LedState;

/** One LED state per alliance color. */
public record AllianceStates(LedState red, LedState blue, LedState unknown) {}
