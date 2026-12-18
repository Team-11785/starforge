package org.team11785.starforge.diagnostics;

import org.littletonrobotics.junction.AutoLogOutputManager;

/**
 * AdvantageKit only reads {@code @AutoLogOutput} methods in the robot's own packages. Library
 * classes such as the swerve {@code Drive} use them too, so the robot calls {@link #allow()} once
 * in its {@code Robot} constructor, before the {@code RobotContainer} is built.
 */
public final class StarforgeAutoLogOutputs {
  private static final String LIBRARY_PACKAGE = "org.team11785.starforge";

  private StarforgeAutoLogOutputs() {}

  public static void allow() {
    AutoLogOutputManager.addPackage(LIBRARY_PACKAGE);
  }
}
