/**
 * The ready-to-shoot gate: one {@link ReadyCheck} per reason not to shoot, checked in order by
 * {@link ReadyToShootGate}, which reports the first {@link ShotBlocker} and debounces the
 * all-clear.
 */
package org.team11785.starforge.aiming.ready;
