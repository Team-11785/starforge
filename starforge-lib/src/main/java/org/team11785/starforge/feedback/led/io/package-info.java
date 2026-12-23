/**
 * LED hardware: a WPILib {@code AddressableLED} strip on PWM ({@link LedIOAddressable}, one per
 * Systemcore), a CTRE CANdle through Phoenix 6 with on-device animations ({@link LedIOCandle}), and
 * REV Blinkins on PWM through a state-to-pattern table ({@link LedIOBlinkin}). Hardware calls sit
 * behind small output interfaces so the translation logic is tested without the HAL.
 */
package org.team11785.starforge.feedback.led.io;
