package org.team11785.starforge.mechanism;

import org.team11785.starforge.mechanism.config.ControlOutput;
import org.team11785.starforge.mechanism.config.CurrentLimits;
import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.ElevatorStage;
import org.team11785.starforge.mechanism.elevator.ElevatorStages;
import org.team11785.starforge.mechanism.flywheel.FlywheelConfig;
import org.team11785.starforge.mechanism.model.FeedforwardFromModel;
import org.team11785.starforge.mechanism.model.ModelFeedforward;
import org.team11785.starforge.mechanism.pivot.PivotConfig;
import org.team11785.starforge.mechanism.pivot.PivotEncoder;
import org.wpilib.math.util.UnitConversions;

/** Variations of the Manta-like test configs. */
public final class ConfigVariants {
  public static final double SECOND_STAGE_METERS = 0.57;
  public static final double THIRD_STAGE_METERS = 1.18;
  public static final double FIRST_STAGE_MASS_KG = UnitConversions.lbsToKilograms(12.0);
  public static final double SECOND_STAGE_MASS_KG = UnitConversions.lbsToKilograms(18.0);
  public static final double THIRD_STAGE_MASS_KG = UnitConversions.lbsToKilograms(24.0);

  private static final double NO_FRICTION = 0.0;
  private static final double TORQUE_KP_AMPS_PER_METER = 2000.0;
  private static final double TORQUE_KD_AMPS_PER_METER_PER_SECOND = 100.0;

  private ConfigVariants() {}

  public static ElevatorConfig elevatorWithGains(MechanismGains gains) {
    ElevatorConfig base = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
    return new ElevatorConfig(
        base.name(),
        base.motors(),
        base.drumRadiusMeters(),
        base.movingMassKg(),
        base.mastAngleRadians(),
        base.travel(),
        base.toleranceMeters(),
        gains,
        base.motion());
  }

  public static ElevatorConfig elevatorWithMotors(MotorGroupConfig motors) {
    ElevatorConfig base = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
    return new ElevatorConfig(
        base.name(),
        motors,
        base.drumRadiusMeters(),
        base.movingMassKg(),
        base.mastAngleRadians(),
        base.travel(),
        base.toleranceMeters(),
        base.gains(),
        base.motion());
  }

  /** 6328's three stages: heavier as the carriage picks up each stage. */
  public static ElevatorConfig stagedElevator() {
    ElevatorConfig base = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
    return new ElevatorConfig(
        base.name(),
        base.motors(),
        base.drumRadiusMeters(),
        FIRST_STAGE_MASS_KG,
        base.mastAngleRadians(),
        base.travel(),
        base.toleranceMeters(),
        base.gains(),
        base.motion(),
        ElevatorStages.of(
            stage(base, base.travel().minimum(), FIRST_STAGE_MASS_KG),
            stage(base, SECOND_STAGE_METERS, SECOND_STAGE_MASS_KG),
            stage(base, THIRD_STAGE_METERS, THIRD_STAGE_MASS_KG)));
  }

  public static ElevatorConfig torqueCurrentElevator() {
    ElevatorConfig base = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
    MotorGroupConfig motors = base.motors();
    Gearbox gearbox = motors.gearbox();
    ModelFeedforward amps =
        FeedforwardFromModel.elevator(
                gearbox, base.drumRadiusMeters(), base.movingMassKg(), base.mastAngleRadians())
            .inTorqueCurrent(gearbox);
    return new ElevatorConfig(
        base.name(),
        new MotorGroupConfig(
            motors.ids(),
            gearbox,
            motors.leaderInverted(),
            motors.brakeWhenIdle(),
            motors.currentLimits(),
            ControlOutput.TORQUE_CURRENT_FOC),
        base.drumRadiusMeters(),
        base.movingMassKg(),
        base.mastAngleRadians(),
        base.travel(),
        base.toleranceMeters(),
        amps.withFeedback(
            TORQUE_KP_AMPS_PER_METER, TORQUE_KD_AMPS_PER_METER_PER_SECOND, NO_FRICTION),
        base.motion());
  }

  public static PivotConfig pivotWithEncoder(PivotEncoder encoder) {
    PivotConfig base = MantaLikeConfigs.pivot(ProfileShape.TRAPEZOID);
    return new PivotConfig(
        base.name(),
        base.motors(),
        base.momentOfInertiaKgMetersSquared(),
        base.massKg(),
        base.centerOfMassRadiusMeters(),
        base.travel(),
        base.startingAngleRadians(),
        base.toleranceRadians(),
        base.gains(),
        base.motion(),
        encoder);
  }

  public static FlywheelConfig flywheelBraked(boolean brakeWhenIdle) {
    FlywheelConfig base = MantaLikeConfigs.flywheel();
    MotorGroupConfig motors = base.motors();
    return new FlywheelConfig(
        base.name(),
        new MotorGroupConfig(
            motors.ids(),
            motors.gearbox(),
            motors.leaderInverted(),
            brakeWhenIdle,
            motors.currentLimits()),
        base.momentOfInertiaKgMetersSquared(),
        base.toleranceRadiansPerSecond(),
        base.gains());
  }

  public static MotorGroupConfig withCurrentLimits(MotorGroupConfig motors, CurrentLimits limits) {
    return new MotorGroupConfig(
        motors.ids(), motors.gearbox(), motors.leaderInverted(), motors.brakeWhenIdle(), limits);
  }

  private static ElevatorStage stage(ElevatorConfig base, double startsAt, double massKg) {
    ModelFeedforward model =
        FeedforwardFromModel.elevator(
            base.motors().gearbox(), base.drumRadiusMeters(), massKg, base.mastAngleRadians());
    return new ElevatorStage(startsAt, massKg, NO_FRICTION, model.kG(), model.kA());
  }
}
