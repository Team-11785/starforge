package org.team11785.starforge.superstructure;

/**
 * When a step of an edge counts as done, and when an edge gives up.
 *
 * @param settleSeconds how long every joint of a step must stay at its goal (the debounce)
 * @param timeoutSeconds how long one edge may take before the superstructure holds and alerts
 */
public record TransitionTiming(double settleSeconds, double timeoutSeconds) {}
