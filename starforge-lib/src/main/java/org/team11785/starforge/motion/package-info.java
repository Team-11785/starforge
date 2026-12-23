/**
 * Allocation-free motion profiles, stepped once per loop from wherever the setpoint is now. {@link
 * TrapezoidMotion} limits speed and acceleration, {@link ExponentialMotion} follows a kV/kA motor
 * model, and both move a {@link ProfileState} in place.
 */
package org.team11785.starforge.motion;
