/**
 * LEDs driven by a priority arbiter. {@link LedStatus} owns one strip split into named {@link
 * LedSegment}s; subsystems hold a {@code FeedbackRequest} for an {@link LedState}, and each loop
 * the highest-priority active request on each segment renders into the pixel buffer and goes to the
 * {@link LedIO} (AddressableLED, CANdle, Blinkin, Sim or None). The chosen state per segment is
 * logged under {@code LEDs/<segment>/}.
 */
package org.team11785.starforge.feedback.led;
