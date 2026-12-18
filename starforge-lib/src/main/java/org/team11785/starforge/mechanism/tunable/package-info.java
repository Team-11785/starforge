/**
 * Live-tunable gains and motion constraints. A {@link TunableNumber} is a strategy: {@link
 * LoggedTunableNumber} reads a dashboard value through AdvantageKit (so replay sees the same
 * value), {@link FixedNumber} never changes. {@link TunableGains} and {@link TunableMotion} group
 * them, report a change once and build the new record only then, so nothing allocates per loop.
 */
package org.team11785.starforge.mechanism.tunable;
