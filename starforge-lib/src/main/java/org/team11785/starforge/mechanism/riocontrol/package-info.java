/**
 * Systemcore-side position control, for a mechanism whose only trustworthy sensor is wired to the
 * Systemcore: a WPILib {@code ProfiledPIDController} plus the same feedforward the Talon would use,
 * run once per 20 ms loop, driving the Talon in voltage mode. Prefer seed and check ({@code
 * mechanism.seed}); this runs 20 times slower than a Talon's own loop.
 */
package org.team11785.starforge.mechanism.riocontrol;
