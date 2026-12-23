package org.team11785.starforge.mechanism.voltagetest;

import org.team11785.starforge.mechanism.steptest.StepTestable;

/** A mechanism subsystem whose feedforward can be measured with {@link MechanismVoltageTest}. */
public interface VoltageTestable extends VoltageTestTarget, StepTestable {}
