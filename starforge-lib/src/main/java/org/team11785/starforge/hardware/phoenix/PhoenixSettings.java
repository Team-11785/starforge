package org.team11785.starforge.hardware.phoenix;

/**
 * Robot-wide Phoenix choices.
 *
 * @param useFoc whether control requests use field-oriented control (Phoenix Pro)
 * @param controlSignalHz update rate of position, velocity and voltage
 * @param healthSignalHz update rate of current and temperature
 */
public record PhoenixSettings(boolean useFoc, double controlSignalHz, double healthSignalHz) {}
