/**
 * Limit switches and hall-effect sensors on Systemcore DIOs behind {@link LimitSwitchIO}, with a
 * normally-open or normally-closed DIO implementation, a sim that trips from the mechanism's true
 * position with hysteresis, and none. Normally closed fails safe: a cut wire reads pressed.
 */
package org.team11785.starforge.sensor.limit;
