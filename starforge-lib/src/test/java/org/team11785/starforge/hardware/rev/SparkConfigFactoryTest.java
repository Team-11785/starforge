package org.team11785.starforge.hardware.rev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.math.system.plant.DCMotor;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.config.CanMotorIds;
import org.team11785.starforge.mechanism.config.CurrentLimits;
import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.HardwareLimits;
import org.team11785.starforge.mechanism.config.LimitSwitchSource;
import org.team11785.starforge.mechanism.config.LimitSwitchSourceType;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.config.SoftLimits;

class SparkConfigFactoryTest {
  private static final double EPSILON = 1e-12;
  private static final int LEADER_ID = 12;
  private static final int FOLLOWER_ID = 13;
  private static final double REDUCTION = 9.0;
  private static final double DRUM_RADIUS_METERS = 0.025;
  private static final double STATOR_AMPS = 49.6;
  private static final double SUPPLY_AMPS = 40.0;
  private static final MechanismGains GAINS = new MechanismGains(36.0, 0.6, 0.15, 0.4, 2.5, 0.1);
  private static final MotorGroupConfig MOTORS =
      new MotorGroupConfig(
          new CanMotorIds("rio", LEADER_ID, FOLLOWER_ID, true),
          new Gearbox(DCMotor.getNeoVortex(1), 2, REDUCTION),
          true,
          true,
          new CurrentLimits(STATOR_AMPS, SUPPLY_AMPS));

  private final SparkSettings settings = SparkSettings.defaults();
  private final SparkUnits units =
      new SparkUnits(
          MechanismUnits.linear(MOTORS.gearbox(), DRUM_RADIUS_METERS), settings.nominalVolts());
  private final RecordingSparkConfigTarget target = new RecordingSparkConfigTarget();

  @Test
  void baseTakesOutputCurrentCompensationAndEncoderFromTheConfig() {
    SparkConfigFactory.base(target, MOTORS, SparkMotorType.NEO_VORTEX, units, settings);

    assertTrue(target.inverted);
    assertTrue(target.brakeWhenIdle);
    assertEquals(50, target.smartCurrentLimitAmps);
    assertEquals(12.0, target.nominalVolts, EPSILON);
    assertEquals(units.positionFactor(), target.positionFactor, EPSILON);
    assertEquals(units.velocityFactor(), target.velocityFactor, EPSILON);
    assertFalse(target.hallSensor);
    assertEquals(SparkSignalPeriods.REVLIB_DEFAULTS, target.periods);
  }

  @Test
  void neoEncoderFilterUsesTheHallSensorSettings() {
    SparkConfigFactory.base(target, MOTORS, SparkMotorType.NEO, units, settings);

    assertTrue(target.hallSensor);
    assertEquals(SparkConfigFactory.ENCODER_MEASUREMENT_PERIOD_MS, target.measurementPeriodMs);
    assertEquals(SparkConfigFactory.ENCODER_AVERAGE_DEPTH, target.averageDepth);
  }

  @Test
  void followerFollowsTheLeaderAgainstItWhenOpposed() {
    SparkConfigFactory.follower(target, MOTORS, settings);

    assertEquals(LEADER_ID, target.followedLeaderId);
    assertTrue(target.opposesLeader);
    assertEquals(50, target.smartCurrentLimitAmps);
  }

  @Test
  void elevatorSlotHasDutyCyclePidAndVoltFeedforwardInMeters() {
    SparkConfigFactory.slots(
        target,
        units,
        new MechanismGains[] {GAINS},
        SparkGravityType.CONSTANT,
        SparkFeedforwardPlacement.ON_SPARK);

    assertEquals(36.0 / 12.0, target.kP[0], EPSILON);
    assertEquals(0.6 * 1000.0 / 12.0, target.kD[0], EPSILON);
    assertEquals(0.15, target.kS[0], EPSILON);
    assertEquals(2.5, target.kV[0], EPSILON);
    assertEquals(0.1, target.kA[0], EPSILON);
    assertEquals(0.4, target.kG[0], EPSILON);
    assertNull(target.kCos[0]);
  }

  @Test
  void armWritesOnlyKCosWithARadianRatio() {
    SparkConfigFactory.slots(
        target,
        units,
        new MechanismGains[] {GAINS},
        SparkGravityType.COSINE,
        SparkFeedforwardPlacement.ON_SPARK);

    assertNull(target.kG[0]);
    assertEquals(0.4, target.kCos[0], EPSILON);
    assertEquals(1.0 / (2.0 * Math.PI), target.kCosRatio[0], EPSILON);
  }

  @Test
  void roborioFeedforwardLeavesTheSparkTermsAtZeroAndKeepsThePid() {
    SparkConfigFactory.slots(
        target,
        units,
        new MechanismGains[] {GAINS},
        SparkGravityType.CONSTANT,
        SparkFeedforwardPlacement.ROBORIO);

    assertEquals(36.0 / 12.0, target.kP[0], EPSILON);
    assertEquals(0.0, target.kS[0], EPSILON);
    assertEquals(0.0, target.kV[0], EPSILON);
    assertEquals(0.0, target.kA[0], EPSILON);
    assertEquals(0.0, target.kG[0], EPSILON);
  }

  @Test
  void exponentialProfilesPutTheFeedforwardOnTheRoborio() {
    assertEquals(
        SparkFeedforwardPlacement.ROBORIO,
        SparkFeedforwardPlacement.forShape(ProfileShape.EXPONENTIAL));
    assertEquals(
        SparkFeedforwardPlacement.ON_SPARK,
        SparkFeedforwardPlacement.forShape(ProfileShape.TRAPEZOID));
  }

  @Test
  void eachStageGetsItsOwnSlot() {
    MechanismGains upper = new MechanismGains(36.0, 0.6, 0.2, 0.7, 2.5, 0.2);
    SparkConfigFactory.slots(
        target,
        units,
        new MechanismGains[] {GAINS, upper},
        SparkGravityType.CONSTANT,
        SparkFeedforwardPlacement.ON_SPARK);

    assertEquals(2, target.slotsWritten);
    assertEquals(0.7, target.kG[1], EPSILON);
  }

  @Test
  void moreThanFourSlotsIsRefused() {
    MechanismGains[] five = {GAINS, GAINS, GAINS, GAINS, GAINS};

    assertThrows(IllegalArgumentException.class, new SlotsWriting(units, five));
  }

  @Test
  void maxMotionTakesCruiseAndAccelerationInMechanismUnitsForEverySlot() {
    SparkConfigFactory.maxMotion(
        target, new MotionConstraints(1.5, 6.0, 0.0, ProfileShape.TRAPEZOID), 2);

    assertEquals(1.5, target.cruiseVelocity[1], EPSILON);
    assertEquals(6.0, target.maxAcceleration[1], EPSILON);
  }

  @Test
  void boundedSoftLimitsAreEnabledInMechanismUnits() {
    SparkConfigFactory.softLimits(target, new SoftLimits(0.0, 1.4));

    assertTrue(target.softLimitsEnabled);
    assertEquals(1.4, target.forwardSoftLimit, EPSILON);
  }

  @Test
  void unboundedSoftLimitsAreDisabled() {
    SparkConfigFactory.softLimits(target, SoftLimits.UNLIMITED);

    assertFalse(target.softLimitsEnabled);
  }

  @Test
  void dataPortHomeSwitchStopsAndSetsThePosition() {
    SparkConfigFactory.hardwareLimits(target, HardwareLimits.reverseHomeOnSpark(true, 0.02));

    assertTrue(target.reverseStops);
    assertTrue(target.reverseNormallyClosed);
    assertTrue(target.reverseSetsPosition);
    assertEquals(0.02, target.reversePosition, EPSILON);
    assertFalse(target.forwardStops);
  }

  @Test
  void ctreLimitSourcesAreRefused() {
    HardwareLimits talonPin = HardwareLimits.reverseHome(true, 0.0);
    HardwareLimits candi =
        new HardwareLimits(
            LimitSwitchSource.remote(LimitSwitchSourceType.REMOTE_CANDI_S1, 3, true),
            LimitSwitchSource.DISABLED);

    assertThrows(IllegalArgumentException.class, new HardwareLimitsWriting(talonPin));
    assertThrows(IllegalArgumentException.class, new HardwareLimitsWriting(candi));
  }

  @Test
  void absoluteFeedbackReadsRadiansAndConvertsTheOffset() {
    SparkConfigFactory.absoluteFeedback(target, -0.1, true, 1.0);

    assertEquals(SparkFeedbackSensor.DATA_PORT_ABSOLUTE, target.feedbackSensor);
    assertEquals(2.0 * Math.PI, target.absolutePositionFactor, EPSILON);
    assertEquals(2.0 * Math.PI / 60.0, target.absoluteVelocityFactor, EPSILON);
    assertEquals(0.1, target.absoluteZeroOffset, EPSILON);
    assertTrue(target.absoluteInverted);
  }
}
