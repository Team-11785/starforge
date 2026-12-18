/**
 * The built-in LED states and the sources that switch them from robot state: errors from WPILib
 * {@code Alert}s, brownout and low battery, the endgame countdown, and the disabled alliance color
 * with "robot ready". {@link RobotStatusLeds} wires them all into an {@code LedStatus}; {@link
 * DefaultLedStates} also holds the mechanism states (piece held, aligned, intaking, idle) for
 * subsystems to request.
 */
package org.team11785.starforge.feedback.led.status;
