package org.team11785.starforge.mechanism.homing;

import org.wpilib.command2.Subsystem;

/** A mechanism subsystem that can home against a hard stop. */
public interface Homeable extends HomingTarget, Subsystem {}
