/**
 * A turret: a rotary joint that turns more than a full circle but is limited by its cable wrap.
 * {@link Turret} is the subsystem, configured by {@link TurretConfig}; {@link TurretGoalSelector}
 * picks the reachable equivalent of a goal angle and {@link TurretFrame} converts field angles to
 * turret angles.
 */
package org.team11785.starforge.mechanism.turret;
