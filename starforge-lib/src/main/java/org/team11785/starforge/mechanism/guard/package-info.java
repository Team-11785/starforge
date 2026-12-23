/**
 * A software guard that stops a mechanism driving into a pressed Systemcore limit switch. It acts
 * once per 20 ms loop, so it is about 20 ms slower than a Talon FX hardware limit ({@code
 * HardwareLimits}), which cuts output in the Talon's own 1 kHz loop. Use it only for switches that
 * cannot be wired to the Talon.
 */
package org.team11785.starforge.mechanism.guard;
