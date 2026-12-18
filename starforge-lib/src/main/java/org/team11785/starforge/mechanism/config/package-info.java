/**
 * Config records shared by every mechanism: CAN ids, gearbox, current limits, gains, Motion Magic
 * constraints and soft limits, all in mechanism units. {@link MechanismUnits} converts those units
 * to the motor controller's mechanism rotations. Nothing here is Phoenix-specific, so other motor
 * controllers can use the same records.
 */
package org.team11785.starforge.mechanism.config;
