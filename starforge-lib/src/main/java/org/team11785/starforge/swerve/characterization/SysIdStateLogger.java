package org.team11785.starforge.swerve.characterization;

import edu.wpi.first.wpilibj.sysid.SysIdRoutineLog;
import java.util.function.Consumer;
import org.littletonrobotics.junction.Logger;

/** Logs which SysId test is running, so AdvantageScope can cut the log into tests. */
public class SysIdStateLogger implements Consumer<SysIdRoutineLog.State> {
  private final String key;

  public SysIdStateLogger(String key) {
    this.key = key;
  }

  @Override
  public void accept(SysIdRoutineLog.State state) {
    Logger.recordOutput(key, state.toString());
  }
}
