/**
 * REV swerve hardware: SPARK MAX or SPARK Flex drive and steer with NEO-family motors, the steer
 * angle from a through-bore on the steer Spark's data port (REV MAXSwerve) or a CANcoder (SDS and
 * others). {@link SparkSwerve} is the counterpart of {@code tuner.TunerSwerve}. Spark status frames
 * carry no timestamps, so odometry samples ride the shared {@code
 * hardware.phoenix.PhoenixOdometryThread} and are stamped with the Systemcore's clock when read.
 * Needs the REVLib vendordep (and Phoenix 6 for the odometry thread, which Starforge already
 * requires).
 */
package org.team11785.starforge.swerve.io.rev;
