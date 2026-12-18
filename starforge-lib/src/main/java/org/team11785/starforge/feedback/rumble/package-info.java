/**
 * Controller rumble with the same priority requests as the LEDs. {@link RumbleStatus} picks the
 * highest-priority active {@link RumbleState} each loop and drives a {@link RumbleOutput}; timed
 * patterns ({@link PulseRumble}) end on their own, steady ones ({@link SteadyRumble}) last while
 * requested.
 */
package org.team11785.starforge.feedback.rumble;
