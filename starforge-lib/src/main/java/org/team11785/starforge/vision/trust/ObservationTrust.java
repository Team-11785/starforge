package org.team11785.starforge.vision.trust;

/**
 * Scales the baseline standard deviations for one kind of solve. Below 1 trusts it more.
 *
 * @param angularFactor {@code Double.POSITIVE_INFINITY} when the solve says nothing about heading
 */
public record ObservationTrust(double linearFactor, double angularFactor) {}
