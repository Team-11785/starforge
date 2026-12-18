package org.team11785.starforge.swerve.characterization;

import edu.wpi.first.wpilibj.sysid.SysIdRoutineLog;
import java.util.function.Consumer;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.swerve.Drive;

/**
 * Logs every steer motor's position, velocity and voltage in mechanism rotations while a steer
 * SysId test runs, so kS, kV and kA come out in the units Phoenix's Slot0 takes.
 */
public class SteerSysIdLogger implements Consumer<SysIdRoutineLog> {
  private static final String KEY_PREFIX = "Drive/SteerSysId/Module";

  private final Drive drive;
  private final String[] positionKeys;
  private final String[] velocityKeys;
  private final String[] voltageKeys;

  public SteerSysIdLogger(Drive drive) {
    this.drive = drive;
    positionKeys = moduleKeys(drive.getModuleCount(), "/PositionRotations");
    velocityKeys = moduleKeys(drive.getModuleCount(), "/VelocityRotationsPerSec");
    voltageKeys = moduleKeys(drive.getModuleCount(), "/AppliedVolts");
  }

  @Override
  public void accept(SysIdRoutineLog routineLog) {
    for (int i = 0; i < positionKeys.length; i++) {
      logModule(i);
    }
  }

  private void logModule(int moduleIndex) {
    Logger.recordOutput(positionKeys[moduleIndex], drive.getSteerPositionRotations(moduleIndex));
    Logger.recordOutput(
        velocityKeys[moduleIndex], drive.getSteerVelocityRotationsPerSec(moduleIndex));
    Logger.recordOutput(voltageKeys[moduleIndex], drive.getSteerAppliedVolts(moduleIndex));
  }

  private static String[] moduleKeys(int moduleCount, String suffix) {
    String[] keys = new String[moduleCount];
    for (int i = 0; i < moduleCount; i++) {
      keys[i] = KEY_PREFIX + i + suffix;
    }
    return keys;
  }
}
