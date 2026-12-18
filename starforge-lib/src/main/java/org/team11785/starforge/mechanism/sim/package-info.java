/**
 * A simulated motor controller. {@link SimMotorDriver} runs a {@link SimControl} (neutral, voltage,
 * velocity or profiled position) at 1 kHz over a {@link SimPlant}, applying soft limits, the stator
 * current limit and the battery clamp like a Talon FX. Everything here runs in plain JUnit without
 * WPILib native libraries.
 */
package org.team11785.starforge.mechanism.sim;
