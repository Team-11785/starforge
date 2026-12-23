package org.team11785.starforge.sensor.distance;

/**
 * A CANrange used as a distance sensor.
 *
 * @param busName the CAN bus name ("can_s0" to "can_s4", or a CANivore name)
 * @param canId the CANrange's id
 * @param range the distances it reads reliably (about 0 to 2 m in short-range mode)
 */
public record CANrangeDistanceConfig(String busName, int canId, DistanceRange range) {}
