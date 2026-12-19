/**
 * REV SPARK MAX and SPARK Flex plumbing shared by every mechanism IO, the REV counterpart of {@code
 * hardware.phoenix}. {@link SparkConfigFactory} turns the records in {@code mechanism.config} into
 * Spark settings in mechanism units (meters or radians, set through the encoder conversion factors)
 * and writes them through the {@link SparkConfigTarget} adapter; {@link SparkMotorGroup} drives a
 * leader and optional follower. Needs the REVLib vendordep: REVLib is {@code compileOnly}, so a
 * robot without it gets {@code NoClassDefFoundError} only if it builds a Spark IO.
 */
package org.team11785.starforge.hardware.rev;
