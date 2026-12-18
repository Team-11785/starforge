package org.team11785.starforge.feedback.rumble;

import org.team11785.starforge.feedback.Prioritized;

/** One way the controller can rumble, and how much it matters. */
public record RumbleState(String name, int priority, RumblePattern pattern)
    implements Prioritized {}
