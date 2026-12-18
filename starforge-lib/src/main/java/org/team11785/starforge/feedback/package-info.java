/**
 * Driver feedback through priority requests. Subsystems and status sources hold a {@link
 * FeedbackRequest} and switch it on or off; an arbiter ({@code led.LedStatus}, {@code
 * rumble.RumbleStatus}) picks the highest-priority active request each loop. Nothing outside an
 * arbiter touches the LEDs or the rumble motors.
 */
package org.team11785.starforge.feedback;
