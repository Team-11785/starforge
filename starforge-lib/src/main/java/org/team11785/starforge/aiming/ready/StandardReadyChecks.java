package org.team11785.starforge.aiming.ready;

import org.team11785.starforge.aiming.ShotMap;
import org.team11785.starforge.aiming.ShotTarget;

/**
 * The usual checks, cheapest reason first: in range, robot speed, robot acceleration, flywheel,
 * hood, aim.
 */
public final class StandardReadyChecks {
  private StandardReadyChecks() {}

  public static AimOnTarget aimCheck(ReadyGateSettings settings, ShotTarget target) {
    return new AimOnTarget(
        target.radiusMeters(),
        settings.usableTargetFraction(),
        settings.minimumAimToleranceRadians());
  }

  public static ReadyCheck[] create(ReadyGateSettings settings, ShotMap map, AimOnTarget aim) {
    return new ReadyCheck[] {
      new InShotRange(map.minimumDistanceMeters(), map.maximumDistanceMeters()),
      new RobotSlowEnough(settings.maxRobotSpeedMetersPerSec()),
      new RobotSteadyEnough(settings.maxRobotAccelerationMetersPerSecSquared()),
      new FlywheelAtSpeed(settings.flywheelToleranceRadiansPerSecond()),
      new HoodAtAngle(settings.hoodToleranceRadians()),
      aim
    };
  }
}
