/**
 * How much to trust a vision pose. {@link StdDevModel} is the strategy ({@link
 * DistanceSquaredStdDevModel} with per-solve {@link ObservationTrust}), {@link MeasurementUse}
 * keeps only the translation or heading, and {@link VisionStdDevs} carries the result without
 * allocating. {@link VisionTrust} is the older one-call form of the same rules.
 */
package org.team11785.starforge.vision.trust;
