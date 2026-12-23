package org.team11785.starforge.field;

import java.util.Optional;
import org.wpilib.driverstation.Alliance;
import org.wpilib.driverstation.MatchState;

/** Which alliance the Driver Station reports; neither until it reports one. */
public final class AllianceFlip {
  private AllianceFlip() {}

  public static boolean isRedAlliance() {
    return reports(Alliance.RED);
  }

  public static boolean isBlueAlliance() {
    return reports(Alliance.BLUE);
  }

  private static boolean reports(Alliance alliance) {
    Optional<Alliance> reported = MatchState.getAlliance();
    return reported.isPresent() && reported.get() == alliance;
  }
}
