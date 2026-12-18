/**
 * Feedforward from physics. {@link FeedforwardFromModel} predicts kG, kV and kA from the motor
 * model; {@link MechanismFeedforward} computes kS + kG + kV + kA the way a Talon FX does, with a
 * {@link GravityLoad} strategy for how gravity changes with position. The sim package uses both.
 */
package org.team11785.starforge.mechanism.model;
