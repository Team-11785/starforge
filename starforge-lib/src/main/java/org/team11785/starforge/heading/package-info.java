/**
 * Where the robot heading comes from. {@link HeadingSource} is the strategy interface; {@link
 * FallbackHeading} switches from a primary source to a backup without a jump, and {@link
 * EncoderHeading} is the wheel-only last resort. Gyro implementations stay in the robot project.
 */
package org.team11785.starforge.heading;
