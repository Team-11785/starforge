package org.team11785.starforge.swerve;

import org.team11785.starforge.swerve.io.GyroIO;

/**
 * One gyro for the heading chain.
 *
 * @param name logged under {@code Drive/Gyro/<name>}, for example {@code Pigeon2}
 */
public record NamedGyro(GyroIO io, String name) {}
