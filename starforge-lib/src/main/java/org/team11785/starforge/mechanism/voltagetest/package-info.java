/**
 * Measures a mechanism's real feedforward. {@link MechanismVoltageTest} ramps and steps the voltage
 * both ways, stopping each {@link VoltagePass} before the end of travel, and logs which pass is
 * running so {@code starforge fit --mechanism} finds the data by itself.
 */
package org.team11785.starforge.mechanism.voltagetest;
