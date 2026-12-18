package org.team11785.starforge.feedback.led;

import org.team11785.starforge.feedback.Prioritized;
import org.team11785.starforge.feedback.led.pattern.LedPattern;

/** What the drivers should see for one robot condition, and how much it matters. */
public record LedState(String name, int priority, LedPattern pattern) implements Prioritized {}
